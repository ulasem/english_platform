"use strict";

const LEVELS = ["A1", "A2", "B1", "B2", "C1", "C2"];
const MAX_PDF_SIZE = 20 * 1024 * 1024;
const ROLE_LABEL = {TEACHER: "Викладач", STUDENT: "Студент"};

const state = {
    users: [],
    materials: [],
    homeworks: [],
    missingFiles: new Set(),   // fileUrl values that answer 404 on the server
    level: "",                 // materials filter (sent to the server as ?level=)
    search: "",                // materials filter (client side)
    homeworkMaterial: ""       // homeworks filter (material id)
};

const view = document.getElementById("view");


function h(tag, props = {}, ...children) {
    const el = document.createElement(tag);
    const late = {};
    for (const [key, value] of Object.entries(props || {})) {
        if (value === false || value === null || value === undefined) continue;
        if (key === "class") el.className = value;
        else if (key.startsWith("on")) el.addEventListener(key.slice(2).toLowerCase(), value);
        else if (key === "value" || key === "checked" || key === "disabled") late[key] = value;
        else el.setAttribute(key, value === true ? "" : value);
    }
    for (const child of children.flat(Infinity)) {
        if (child === null || child === undefined || child === false) continue;
        el.append(child instanceof Node ? child : document.createTextNode(String(child)));
    }
    Object.assign(el, late); // value of <select> has to be set after its <option>s exist
    return el;
}

const ICONS = {
    plus: "M12 5v14M5 12h14",
    edit: "M12 20h9M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4Z",
    trash: "M3 6h18M8 6V4h8v2M19 6l-1 14H6L5 6M10 11v6M14 11v6",
    eye: "M1 12s4-7 11-7 11 7 11 7-4 7-11 7S1 12 1 12ZM12 9a3 3 0 1 0 0 6 3 3 0 0 0 0-6Z",
    download: "M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4M7 10l5 5 5-5M12 15V3",
    upload: "M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4M17 8l-5-5-5 5M12 3v12",
    file: "M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8ZM14 2v6h6",
    x: "M18 6 6 18M6 6l12 12",
    external: "M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6M15 3h6v6M10 14 21 3"
};

function icon(name) {
    const svg = document.createElementNS("http://www.w3.org/2000/svg", "svg");
    svg.setAttribute("viewBox", "0 0 24 24");
    svg.setAttribute("class", "icon");
    svg.setAttribute("aria-hidden", "true");
    const path = document.createElementNS("http://www.w3.org/2000/svg", "path");
    path.setAttribute("d", ICONS[name]);
    svg.append(path);
    return svg;
}

function iconButton(name, label, onClick, extraClass = "") {
    return h("button", {type: "button", class: "btn btn-ghost btn-icon " + extraClass, title: label, "aria-label": label, onclick: onClick}, icon(name));
}

function toast(text, isError = false) {
    const box = document.getElementById("toasts");
    const el = h("div", {class: "toast" + (isError ? " error" : ""), role: isError ? "alert" : "status"}, text);
    box.append(el);
    setTimeout(() => el.remove(), isError ? 6000 : 3000);
}

function levelColor(level) {
    return "var(--lvl-" + level + ")";
}

function levelBadge(level) {
    return h("span", {class: "badge level", style: "background:" + levelColor(level)}, level);
}

function formatSize(bytes) {
    if (bytes < 1024) return bytes + " Б";
    if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(0) + " КБ";
    return (bytes / 1024 / 1024).toFixed(1) + " МБ";
}

function isLocalFile(url) {
    return typeof url === "string" && url.startsWith("/files/");
}

function downloadUrl(url) {
    return isLocalFile(url) ? url + "?download=true" : url;
}

function coverOf(material) {
    return material.imageUrl || "/img/" + material.level + ".svg";
}

function initials(name) {
    return name.split(/\s+/).filter(Boolean).slice(0, 2).map(part => part[0].toUpperCase()).join("");
}

/** Wrapper around fetch: JSON in/out, and errors carry the text sent by the server. */
async function api(path, {method = "GET", json, body} = {}) {
    const options = {method, headers: {}};
    if (json !== undefined) {
        options.headers["Content-Type"] = "application/json;charset=utf-8";
        options.body = JSON.stringify(json);
    } else if (body) {
        options.body = body;
    }
    let response;
    try {
        response = await fetch(path, options);
    } catch (e) {
        throw new Error("Немає зв'язку із сервером");
    }
    if (!response.ok) {
        throw new Error(await errorText(response));
    }
    return response.status === 204 ? null : response.json();
}

async function errorText(response) {
    if (response.status === 413) return "Файл завеликий (максимум " + formatSize(MAX_PDF_SIZE) + ")";
    try {
        const data = await response.json();
        if (data.message) return data.message;
    } catch (e) { /* not JSON */ }
    return "Помилка сервера (HTTP " + response.status + ")";
}

/* ---------------------------------------------------------------------
 * data loading
 * ------------------------------------------------------------------- */

async function loadMaterials() {
    const query = state.level ? "?level=" + encodeURIComponent(state.level) : "";
    state.materials = await api("/materials" + query);
}

/** Marks uploaded files that no longer exist on the server (e.g. the demo records from DatabaseInitializer). */
async function checkFiles(materials) {
    const urls = [...new Set(materials.map(m => m.fileUrl).filter(isLocalFile))];
    await Promise.all(urls.map(async url => {
        try {
            const response = await fetch(url, {method: "HEAD"});
            if (response.ok) state.missingFiles.delete(url);
            else state.missingFiles.add(url);
        } catch (e) { /* offline: leave as is */ }
    }));
}

/* ---------------------------------------------------------------------
 * modal dialogs
 * ------------------------------------------------------------------- */

function createDialog(title, {wide = false} = {}) {
    const dialog = h("dialog", {class: "modal" + (wide ? " wide" : "")});
    const closeBtn = iconButton("x", "Закрити", () => dialog.close());
    dialog.append(h("div", {class: "modal-head"}, h("h3", {}, title), closeBtn));
    dialog.addEventListener("close", () => dialog.remove());
    dialog.addEventListener("click", event => {
        if (event.target === dialog) dialog.close(); // click on the backdrop
    });
    document.body.append(dialog);
    return dialog;
}

/**
 * Opens a form dialog. `onSubmit` returns a promise; when it throws the message is shown
 * inside the dialog, when it succeeds the dialog closes.
 */
function openForm({title, fields, submitText = "Зберегти", onSubmit, isBusy = () => false}) {
    const dialog = createDialog(title);
    const errorBox = h("div", {class: "form-error", hidden: true, role: "alert"});
    const submit = h("button", {type: "submit", class: "btn btn-primary"}, submitText);
    const cancel = h("button", {type: "button", class: "btn", onclick: () => dialog.close()}, "Скасувати");
    const form = h("form", {novalidate: false},
        h("div", {class: "modal-body"}, errorBox, fields),
        h("div", {class: "modal-foot"}, cancel, submit));

    form.addEventListener("submit", async event => {
        event.preventDefault();
        if (isBusy()) {
            showError("Зачекайте, поки завантажиться файл");
            return;
        }
        submit.disabled = true;
        errorBox.hidden = true;
        try {
            await onSubmit();
            dialog.close();
        } catch (e) {
            showError(e.message);
            submit.disabled = false;
        }
    });

    function showError(text) {
        errorBox.textContent = text;
        errorBox.hidden = false;
    }

    dialog.append(form);
    dialog.showModal();
    const first = form.querySelector("input:not([type=file]), select, textarea");
    if (first) first.focus();
    return dialog;
}

function confirmDialog({title, text, confirmText = "Видалити"}) {
    return new Promise(resolve => {
        const dialog = createDialog(title);
        let answer = false;
        const ok = h("button", {type: "button", class: "btn btn-danger", onclick: () => { answer = true; dialog.close(); }}, confirmText);
        const cancel = h("button", {type: "button", class: "btn", onclick: () => dialog.close()}, "Скасувати");
        dialog.append(h("div", {class: "modal-body"}, h("p", {style: "margin:0"}, text)),
            h("div", {class: "modal-foot"}, cancel, ok));
        dialog.addEventListener("close", () => resolve(answer));
        dialog.showModal();
        cancel.focus();
    });
}

function field(label, control, hint) {
    return h("label", {class: "field"}, h("span", {}, label), control, hint ? h("small", {}, hint) : null);
}

/* ---------------------------------------------------------------------
 * PDF upload control (drag & drop + click)
 * ------------------------------------------------------------------- */

/**
 * Returns {element, getUrl, setUrl, isUploading}.
 * The selected PDF is uploaded right away (POST /files) and the resulting URL is kept in the control.
 */
function createPdfUploader(initialUrl) {
    let fileUrl = initialUrl || "";
    let fileName = "";
    let fileSize = 0;
    let uploading = false;
    let xhr = null;

    const root = h("div", {class: "field"});
    const input = h("input", {type: "file", accept: "application/pdf,.pdf", hidden: true});
    const urlInput = h("input", {type: "text", placeholder: "/files/example.pdf або https://...", value: fileUrl});
    urlInput.addEventListener("input", () => {
        fileUrl = urlInput.value.trim();
        fileName = "";
    });

    function render() {
        root.replaceChildren(h("span", {style: "font-weight:600"}, "PDF-файл"));
        if (uploading) {
            const bar = h("i");
            root.append(h("div", {class: "file-chip", style: "display:block"},
                h("div", {class: "name"}, fileName, " ", h("small", {}, formatSize(fileSize))),
                h("div", {class: "progress"}, bar)));
            xhr.upload.onprogress = e => {
                if (e.lengthComputable) bar.style.width = Math.round(e.loaded / e.total * 100) + "%";
            };
            return;
        }
        if (fileUrl && fileName) {
            root.append(h("div", {class: "file-chip"}, icon("file"),
                h("div", {class: "name"}, fileName, " ", h("small", {}, formatSize(fileSize))),
                h("button", {type: "button", class: "btn", onclick: () => input.click()}, "Замінити")));
        } else {
            const zone = h("div", {class: "dropzone", tabindex: "0", role: "button", "aria-label": "Обрати PDF-файл"},
                icon("upload"),
                h("strong", {}, "Перетягніть PDF сюди або натисніть, щоб обрати"),
                h("span", {}, "Лише .pdf, до " + formatSize(MAX_PDF_SIZE)));
            zone.addEventListener("click", () => input.click());
            zone.addEventListener("keydown", e => {
                if (e.key === "Enter" || e.key === " ") { e.preventDefault(); input.click(); }
            });
            zone.addEventListener("dragover", e => { e.preventDefault(); zone.classList.add("drag"); });
            zone.addEventListener("dragleave", () => zone.classList.remove("drag"));
            zone.addEventListener("drop", e => {
                e.preventDefault();
                zone.classList.remove("drag");
                if (e.dataTransfer.files[0]) upload(e.dataTransfer.files[0]);
            });
            root.append(zone);
        }
        root.append(h("label", {class: "field", style: "margin:10px 0 0"},
            h("small", {}, "Посилання на файл (заповнюється автоматично після завантаження, можна вказати власне)"),
            urlInput), input);
    }

    function upload(file) {
        const isPdf = file.type === "application/pdf" || file.name.toLowerCase().endsWith(".pdf");
        if (!isPdf) { toast("Можна завантажувати лише PDF-файли", true); return; }
        if (file.size > MAX_PDF_SIZE) { toast("Файл завеликий (максимум " + formatSize(MAX_PDF_SIZE) + ")", true); return; }

        const data = new FormData();
        data.append("file", file);
        xhr = new XMLHttpRequest();
        uploading = true;
        fileName = file.name;
        fileSize = file.size;
        render();

        xhr.open("POST", "/files");
        xhr.onload = () => {
            uploading = false;
            if (xhr.status === 201) {
                const result = JSON.parse(xhr.responseText);
                fileUrl = result.fileUrl;
                urlInput.value = fileUrl;
                toast("PDF завантажено");
            } else {
                fileName = "";
                toast(uploadError(xhr), true);
            }
            render();
        };
        xhr.onerror = () => { uploading = false; fileName = ""; toast("Немає зв'язку із сервером", true); render(); };
        xhr.send(data);
    }

    function uploadError(request) {
        if (request.status === 413) return "Файл завеликий (максимум " + formatSize(MAX_PDF_SIZE) + ")";
        try {
            const data = JSON.parse(request.responseText);
            if (data.message) return data.message;
        } catch (e) { /* ignore */ }
        return "Не вдалося завантажити файл (HTTP " + request.status + ")";
    }

    input.addEventListener("change", () => {
        if (input.files[0]) upload(input.files[0]);
        input.value = "";
    });

    render();
    return {
        element: root,
        getUrl: () => fileUrl,
        isUploading: () => uploading
    };
}

/* ---------------------------------------------------------------------
 * PDF viewer
 * ------------------------------------------------------------------- */

async function openViewer(material) {
    if (isLocalFile(material.fileUrl) && state.missingFiles.has(material.fileUrl)) {
        toast("Файл ще не завантажено на сервер. Натисніть «Редагувати» й додайте PDF.", true);
        return;
    }
    const dialog = createDialog(material.title, {wide: true});
    dialog.append(
        h("iframe", {class: "viewer-frame", src: material.fileUrl, title: material.title}),
        h("div", {class: "modal-foot"},
            h("a", {class: "btn", href: material.fileUrl, target: "_blank", rel: "noopener"}, icon("external"), "Відкрити у новій вкладці"),
            h("a", {class: "btn btn-primary", href: downloadUrl(material.fileUrl), download: ""}, icon("download"), "Завантажити")));
    dialog.showModal();
}

/* ---------------------------------------------------------------------
 * MATERIALS
 * ------------------------------------------------------------------- */

function homeworkCount(materialId) {
    return state.homeworks.filter(hw => hw.material && hw.material.id === materialId).length;
}

function materialCard(material) {
    const missing = isLocalFile(material.fileUrl) && state.missingFiles.has(material.fileUrl);
    const count = homeworkCount(material.id);

    return h("article", {class: "card"},
        h("div", {class: "card-cover"},
            h("img", {src: coverOf(material), alt: "", loading: "lazy"}),
            levelBadge(material.level)),
        h("div", {class: "card-body"},
            h("h3", {}, material.title),
            h("div", {class: "meta"},
                h("span", {}, "Викладач: " + (material.teacher ? material.teacher.name : "—")),
                h("span", {}, "Завдань: " + count)),
            h("div", {class: "meta"},
                missing ? h("span", {class: "badge warn"}, "Файл не завантажено") : h("span", {class: "badge pdf"}, "PDF"))),
        h("div", {class: "card-actions"},
            h("button", {type: "button", class: "btn btn-primary", onclick: () => openViewer(material)}, icon("eye"), "Переглянути"),
            missing ? null : h("a", {class: "btn btn-icon", href: downloadUrl(material.fileUrl), download: "", title: "Завантажити", "aria-label": "Завантажити"}, icon("download")),
            h("span", {class: "spacer"}),
            iconButton("edit", "Редагувати", () => openMaterialForm(material)),
            iconButton("trash", "Видалити", () => deleteMaterial(material), "danger")));
}

async function renderMaterials() {
    const search = h("input", {type: "search", placeholder: "Пошук за назвою…", value: state.search, "aria-label": "Пошук"});
    const chips = h("div", {class: "chips", role: "group", "aria-label": "Рівень"},
        ["", ...LEVELS].map(level => h("button", {
            type: "button",
            class: "chip" + (state.level === level ? " active" : ""),
            onclick: async () => {
                state.level = level;
                await renderMaterials();
            }
        }, level || "Усі")));
    const list = h("div");

    view.replaceChildren(
        h("div", {class: "page-head"},
            h("div", {}, h("h2", {}, "Навчальні матеріали"), h("div", {class: "sub"}, "PDF-підручники та посібники за рівнями CEFR")),
            h("button", {type: "button", class: "btn btn-primary", onclick: () => openMaterialForm()}, icon("plus"), "Додати матеріал")),
        h("div", {class: "toolbar"}, h("div", {class: "grow"}, search), chips),
        list);

    function renderList() {
        const query = state.search.trim().toLowerCase();
        const items = state.materials.filter(m => m.title.toLowerCase().includes(query));
        if (!items.length) {
            list.replaceChildren(h("div", {class: "empty"},
                h("strong", {}, "Матеріалів не знайдено"),
                state.materials.length ? "Спробуйте змінити пошуковий запит." : "Додайте перший матеріал кнопкою вище."));
            return;
        }
        list.replaceChildren(h("div", {class: "gallery"}, items.map(materialCard)));
    }

    search.addEventListener("input", () => {
        state.search = search.value;
        renderList();
    });

    list.replaceChildren(h("div", {class: "loading"}, "Завантаження…"));
    try {
        await loadMaterials();
        await checkFiles(state.materials);
        renderList();
    } catch (e) {
        list.replaceChildren(h("div", {class: "empty"}, h("strong", {}, "Не вдалося завантажити матеріали"), e.message));
    }
}

function openMaterialForm(material) {
    const editing = Boolean(material);
    const teachers = state.users.filter(u => u.role === "TEACHER");

    const title = h("input", {type: "text", required: true, maxlength: "255", value: material ? material.title : ""});
    const level = h("select", {required: true, value: material ? material.level : "A1"},
        LEVELS.map(l => h("option", {value: l}, l)));
    const teacher = h("select", {required: true, disabled: editing,
            value: material && material.teacher ? material.teacher.id : (teachers[0] ? teachers[0].id : "")},
        teachers.length
            ? teachers.map(t => h("option", {value: t.id}, t.name))
            : h("option", {value: ""}, "Немає викладачів"));
    const image = h("input", {type: "text", placeholder: "https://… (необов'язково)", value: material && material.imageUrl && !material.imageUrl.startsWith("/img/") ? material.imageUrl : ""});
    const uploader = createPdfUploader(material ? material.fileUrl : "");

    openForm({
        title: editing ? "Редагувати матеріал" : "Новий матеріал",
        isBusy: () => uploader.isUploading(),
        fields: [
            field("Назва", title),
            h("div", {class: "row2"},
                field("Рівень", level),
                field("Викладач", teacher, editing ? "Викладача після створення змінити не можна" : null)),
            uploader.element,
            field("Обкладинка", image, "Якщо порожньо — буде стандартна картинка рівня")
        ],
        onSubmit: async () => {
            if (!uploader.getUrl()) throw new Error("Завантажте PDF-файл або вкажіть посилання на нього");
            const payload = {
                title: title.value,
                level: level.value,
                fileUrl: uploader.getUrl(),
                imageUrl: image.value
            };
            if (editing) {
                await api("/materials/" + material.id, {method: "PUT", json: payload});
            } else {
                if (!teacher.value) throw new Error("Спочатку додайте користувача з роллю «Викладач»");
                payload.teacherId = Number(teacher.value);
                await api("/materials", {method: "POST", json: payload});
            }
            toast(editing ? "Матеріал оновлено" : "Матеріал додано");
            await refreshCurrent(true);
        }
    });
}

async function deleteMaterial(material) {
    const count = homeworkCount(material.id);
    const text = "Видалити матеріал «" + material.title + "»?" +
        (count ? " Разом із ним буде видалено домашніх завдань: " + count + "." : "") +
        (isLocalFile(material.fileUrl) ? " Завантажений PDF також буде видалено." : "");
    if (!await confirmDialog({title: "Видалення матеріалу", text})) return;
    try {
        await api("/materials/" + material.id, {method: "DELETE"});
        toast("Матеріал видалено");
        await refreshCurrent(true);
    } catch (e) {
        toast(e.message, true);
    }
}

/* ---------------------------------------------------------------------
 * HOMEWORKS
 * ------------------------------------------------------------------- */

async function renderHomeworks() {
    view.replaceChildren(h("div", {class: "loading"}, "Завантаження…"));
    try {
        const [homeworks, materials] = await Promise.all([api("/homeworks"), api("/materials")]);
        state.homeworks = homeworks;
        state.materials = materials;
    } catch (e) {
        view.replaceChildren(h("div", {class: "empty"}, h("strong", {}, "Не вдалося завантажити завдання"), e.message));
        return;
    }

    const select = h("select", {"aria-label": "Матеріал", value: state.homeworkMaterial},
        h("option", {value: ""}, "Усі матеріали"),
        state.materials.map(m => h("option", {value: m.id}, m.title + " (" + m.level + ")")));
    select.addEventListener("change", () => {
        state.homeworkMaterial = select.value;
        renderHomeworks();
    });

    const groups = state.materials
        .filter(m => !state.homeworkMaterial || String(m.id) === state.homeworkMaterial)
        .map(m => ({
            material: m,
            items: state.homeworks.filter(hw => hw.material && hw.material.id === m.id)
                .sort((a, b) => a.orderNumber - b.orderNumber)
        }))
        .filter(group => group.items.length || state.homeworkMaterial);

    view.replaceChildren(
        h("div", {class: "page-head"},
            h("div", {}, h("h2", {}, "Домашні завдання"), h("div", {class: "sub"}, "Шаблони завдань до навчальних матеріалів")),
            h("button", {type: "button", class: "btn btn-primary", onclick: () => openHomeworkForm()}, icon("plus"), "Додати завдання")),
        h("div", {class: "toolbar"}, h("div", {class: "grow"}, select)),
        groups.length
            ? h("div", {}, groups.map(homeworkGroup))
            : h("div", {class: "empty"}, h("strong", {}, "Завдань ще немає"), "Додайте завдання до одного з матеріалів."));
}

function homeworkGroup({material, items}) {
    return h("section", {class: "panel group"},
        h("div", {class: "group-head"},
            h("img", {src: coverOf(material), alt: ""}),
            h("h3", {}, material.title),
            levelBadge(material.level)),
        items.length
            ? items.map(homeworkRow)
            : h("div", {class: "empty", style: "padding:24px"}, "До цього матеріалу ще немає завдань."));
}

function homeworkRow(hw) {
    return h("div", {class: "hw-row"},
        h("div", {class: "hw-num"}, hw.orderNumber),
        h("div", {}, h("h4", {}, hw.title), hw.tasksDescription ? h("p", {}, hw.tasksDescription) : null),
        h("div", {class: "row-actions"},
            iconButton("edit", "Редагувати", () => openHomeworkForm(hw)),
            iconButton("trash", "Видалити", () => deleteHomework(hw), "danger")));
}

function openHomeworkForm(homework) {
    const editing = Boolean(homework);
    if (!state.materials.length) {
        toast("Спочатку додайте хоча б один матеріал", true);
        return;
    }
    const selectedMaterial = homework ? homework.material.id : (state.homeworkMaterial || state.materials[0].id);

    const material = h("select", {required: true, value: selectedMaterial},
        state.materials.map(m => h("option", {value: m.id}, m.title + " (" + m.level + ")")));
    const order = h("input", {type: "number", min: "1", step: "1", required: true,
        value: homework ? homework.orderNumber : nextOrder(selectedMaterial)});
    const title = h("input", {type: "text", required: true, maxlength: "255", value: homework ? homework.title : ""});
    const tasks = h("textarea", {maxlength: "2000", placeholder: "Що потрібно виконати…"}, homework ? homework.tasksDescription || "" : "");

    if (!editing) {
        material.addEventListener("change", () => { order.value = nextOrder(Number(material.value)); });
    }

    openForm({
        title: editing ? "Редагувати завдання" : "Нове завдання",
        fields: [
            field("Матеріал", material),
            h("div", {class: "row2"}, field("Номер за порядком", order), field("Назва", title)),
            field("Опис завдань", tasks)
        ],
        onSubmit: async () => {
            const payload = {
                materialId: Number(material.value),
                orderNumber: Number(order.value),
                title: title.value,
                tasksDescription: tasks.value
            };
            if (editing) await api("/homeworks/" + homework.id, {method: "PUT", json: payload});
            else await api("/homeworks", {method: "POST", json: payload});
            toast(editing ? "Завдання оновлено" : "Завдання додано");
            await refreshCurrent();
        }
    });
}

function nextOrder(materialId) {
    const numbers = state.homeworks.filter(hw => hw.material && hw.material.id === Number(materialId)).map(hw => hw.orderNumber);
    return numbers.length ? Math.max(...numbers) + 1 : 1;
}

async function deleteHomework(homework) {
    if (!await confirmDialog({title: "Видалення завдання", text: "Видалити завдання «" + homework.title + "»?"})) return;
    try {
        await api("/homeworks/" + homework.id, {method: "DELETE"});
        toast("Завдання видалено");
        await refreshCurrent();
    } catch (e) {
        toast(e.message, true);
    }
}

/* ---------------------------------------------------------------------
 * USERS
 * ------------------------------------------------------------------- */

async function renderUsers() {
    view.replaceChildren(h("div", {class: "loading"}, "Завантаження…"));
    try {
        state.users = await api("/users");
    } catch (e) {
        view.replaceChildren(h("div", {class: "empty"}, h("strong", {}, "Не вдалося завантажити користувачів"), e.message));
        return;
    }

    const rows = state.users.map(user => h("tr", {},
        h("td", {}, h("div", {class: "user-cell"},
            user.imageUrl
                ? h("img", {class: "avatar", src: user.imageUrl, alt: ""})
                : h("span", {class: "avatar"}, initials(user.name)),
            h("strong", {}, user.name))),
        h("td", {class: "hide-sm"}, user.email),
        h("td", {}, h("span", {class: "badge " + user.role}, ROLE_LABEL[user.role] || user.role)),
        h("td", {class: "actions"},
            iconButton("edit", "Редагувати", () => openUserForm(user)),
            iconButton("trash", "Видалити", () => deleteUser(user), "danger"))));

    view.replaceChildren(
        h("div", {class: "page-head"},
            h("div", {}, h("h2", {}, "Користувачі"), h("div", {class: "sub"}, "Викладачі та студенти платформи")),
            h("button", {type: "button", class: "btn btn-primary", onclick: () => openUserForm()}, icon("plus"), "Додати користувача")),
        state.users.length
            ? h("div", {class: "panel"}, h("table", {class: "table"},
                h("thead", {}, h("tr", {}, h("th", {}, "Ім'я"), h("th", {class: "hide-sm"}, "Email"), h("th", {}, "Роль"), h("th", {}))),
                h("tbody", {}, rows)))
            : h("div", {class: "empty"}, h("strong", {}, "Користувачів ще немає")));
}

function openUserForm(user) {
    const editing = Boolean(user);
    const name = h("input", {type: "text", required: true, value: user ? user.name : ""});
    const email = h("input", {type: "email", required: true, value: user ? user.email : ""});
    const password = h("input", {type: "password", required: !editing, autocomplete: "new-password"});
    const role = h("select", {required: true, value: user ? user.role : "STUDENT"},
        Object.entries(ROLE_LABEL).map(([value, label]) => h("option", {value}, label)));
    const image = h("input", {type: "text", placeholder: "https://… (необов'язково)", value: user && user.imageUrl ? user.imageUrl : ""});

    openForm({
        title: editing ? "Редагувати користувача" : "Новий користувач",
        fields: [
            field("Ім'я", name),
            field("Email", email),
            h("div", {class: "row2"},
                field("Пароль", password, editing ? "Залиште порожнім, щоб не змінювати" : null),
                field("Роль", role)),
            field("Фото", image)
        ],
        onSubmit: async () => {
            const payload = {
                name: name.value,
                email: email.value,
                password: password.value,
                role: role.value,
                imageUrl: image.value.trim() || null
            };
            if (editing) await api("/users/" + user.id, {method: "PUT", json: payload});
            else await api("/users", {method: "POST", json: payload});
            toast(editing ? "Користувача оновлено" : "Користувача додано");
            await refreshCurrent();
        }
    });
}

async function deleteUser(user) {
    if (!await confirmDialog({title: "Видалення користувача", text: "Видалити користувача «" + user.name + "»?"})) return;
    try {
        await api("/users/" + user.id, {method: "DELETE"});
        toast("Користувача видалено");
        await refreshCurrent();
    } catch (e) {
        toast(e.message, true);
    }
}

/* ---------------------------------------------------------------------
 * router
 * ------------------------------------------------------------------- */

const routes = {materials: renderMaterials, homeworks: renderHomeworks, users: renderUsers};

function currentRoute() {
    const name = location.hash.replace("#", "");
    return routes[name] ? name : "materials";
}

/** Re-renders the current tab. `withHomeworks` refreshes homework counts shown on material cards. */
async function refreshCurrent(withHomeworks = false) {
    if (withHomeworks) {
        try { state.homeworks = await api("/homeworks"); } catch (e) { /* ignore */ }
    }
    await routes[currentRoute()]();
}

async function navigate() {
    const route = currentRoute();
    document.querySelectorAll("#tabs a").forEach(a => a.classList.toggle("active", a.dataset.route === route));
    if (route === "materials") {
        // the cards need users (teacher select) and homework counts
        try {
            const [users, homeworks] = await Promise.all([api("/users"), api("/homeworks")]);
            state.users = users;
            state.homeworks = homeworks;
        } catch (e) { /* the view shows its own error */ }
    }
    await routes[route]();
}

window.addEventListener("hashchange", navigate);
navigate();
