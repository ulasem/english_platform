const API_URL = "/materials";

const gallery = document.getElementById("gallery");
const form = document.getElementById("material-form");
const message = document.getElementById("message");

function createCard(material) {
    const card = document.createElement("article");
    card.className = "card";

    const img = document.createElement("img");
    img.src = material.imageUrl || "/img/" + material.level + ".svg";
    img.alt = material.title;

    const body = document.createElement("div");
    body.className = "card-body";

    const title = document.createElement("h3");
    title.textContent = material.title;

    const level = document.createElement("span");
    level.className = "level";
    level.textContent = material.level;

    const teacher = document.createElement("p");
    teacher.textContent = "Teacher: " + (material.teacher ? material.teacher.name : "-");

    const link = document.createElement("a");
    link.href = material.fileUrl;
    link.textContent = "Open file";
    link.target = "_blank";

    const remove = document.createElement("button");
    remove.type = "button";
    remove.className = "delete";
    remove.textContent = "Delete";
    remove.addEventListener("click", () => deleteMaterial(material.id));

    body.append(title, level, teacher, link, remove);
    card.append(img, body);
    return card;
}

function renderMaterials(materials) {
    gallery.innerHTML = "";
    materials.forEach(material => gallery.append(createCard(material)));
}

async function loadMaterials() {
    try {
        const response = await fetch(API_URL);
        if (!response.ok) {
            throw new Error("HTTP " + response.status);
        }
        const materials = await response.json();
        renderMaterials(materials);
    } catch (error) {
        gallery.textContent = "Failed to load materials: " + error.message;
    }
}

async function deleteMaterial(id) {
    try {
        const response = await fetch(API_URL + "/" + id, {method: "DELETE"});
        if (!response.ok) {
            throw new Error("HTTP " + response.status);
        }
        message.textContent = "Material deleted";
        await loadMaterials();
    } catch (error) {
        message.textContent = "Failed to delete: " + error.message;
    }
}

form.addEventListener("submit", async event => {
    event.preventDefault();
    const material = {
        title: document.getElementById("title").value,
        level: document.getElementById("level").value,
        fileUrl: document.getElementById("fileUrl").value,
        imageUrl: document.getElementById("imageUrl").value
    };
    try {
        const response = await fetch(API_URL, {
            method: "POST",
            headers: {"Content-Type": "application/json;charset=utf-8"},
            body: JSON.stringify(material)
        });
        if (!response.ok) {
            throw new Error("HTTP " + response.status);
        }
        form.reset();
        message.textContent = "Material saved";
        await loadMaterials();
    } catch (error) {
        message.textContent = "Failed to save: " + error.message;
    }
});

loadMaterials();
