document.addEventListener("DOMContentLoaded", () => {
    const csrfToken = document.querySelector("meta[name='_csrf']").getAttribute("content");
    const csrfHeader = document.querySelector("meta[name='_csrf_header']").getAttribute("content");

    const athletesContainer = document.getElementById("athletes-container");
    const addForm = document.getElementById("addAthleteForm");
    const editForm = document.getElementById("editAthleteForm");
    const countryFilterInput = document.getElementById("countryFilter");
    const countryFilterBtn = document.getElementById("countryFilterBtn");

    const renderAthleteCard = (athlete) => {
        return `
            <div class="col" id="athlete-col-${athlete.id}">
                <div class="card h-100 shadow-sm position-relative">
                    <img src="${athlete.picture && athlete.picture.trim() !== '' ? athlete.picture : '/images/Unknown_person.jpg'}"
                         alt="Athlete Image"
                         class="card-img-top"
                         style="height: 200px; object-fit: cover;">

                    <div class="card-body">
                        <h5 class="card-title text-primary">${athlete.name}</h5>
                        <p class="card-text mb-1"><strong>ID:</strong> ${athlete.id}</p>
                        <p class="card-text mb-1">
                            <strong>Active:</strong>
                            <span class="${athlete.active ? 'text-success fw-bold' : 'text-danger fw-bold'}">
                                ${athlete.active ? 'Yes' : 'No'}
                            </span>
                        </p>
                        <p class="card-text mb-1"><strong>Birth Date:</strong> ${athlete.birthDate}</p>
                        <p class="card-text mb-1"><strong>Height:</strong> ${athlete.height ? athlete.height.toFixed(2) : '0.00'} m</p>
                        <p class="card-text">
                            <strong>Country:</strong> ${athlete.countryName || 'N/A'}
                        </p>
                    </div>

                    <div class="card-footer bg-transparent border-0 d-grid gap-2">
                        <a href="/athletes/${athlete.id}" class="btn btn-sm btn-outline-primary">Details</a>
                        <button type="button" class="btn btn-sm btn-outline-secondary edit-athlete-btn" 
                                data-id="${athlete.id}" 
                                data-name="${athlete.name}" 
                                data-active="${athlete.active}" 
                                data-height="${athlete.height}"
                                data-country="${athlete.countryName}"
                                data-bs-toggle="modal" data-bs-target="#editAthleteModal">
                            Edit
                        </button>
                        <button type="button" class="btn btn-sm btn-outline-danger delete-athlete-btn" 
                                data-id="${athlete.id}" data-name="${athlete.name}">
                            Delete
                        </button>
                    </div>
                </div>
            </div>
        `;
    };
    if (addForm) {
        addForm.addEventListener("submit", async (e) => {
            e.preventDefault();
            const formData = new FormData(addForm);
            const athleteData = {
                name: formData.get("name"),
                active: formData.get("active") === "on",
                birthDate: formData.get("birthDate"),
                height: parseFloat(formData.get("height")),
                countryName: formData.get("countryName"),
                picture: formData.get("picture") || null
            };

            const response = await fetch("/api/athletes", {
                method: "POST",
                headers: { 
                    "Content-Type": "application/json",
                    [csrfHeader]: csrfToken
                },
                body: JSON.stringify(athleteData)
            });

            if (response.ok) {
                const newAthlete = await response.json();
                athletesContainer.insertAdjacentHTML("beforeend", renderAthleteCard(newAthlete));
                bootstrap.Modal.getInstance(document.getElementById('addAthleteModal')).hide();
                addForm.reset();
            } else if (response.status === 400) {
                const errors = await response.json();
                alert("Validation Failed: " + JSON.stringify(errors));
            } else {
                alert("Error adding athlete.");
            }
        });
    }
    athletesContainer.addEventListener("click", (e) => {
        if (e.target.classList.contains("edit-athlete-btn")) {
            const btn = e.target;
            editForm.elements["id"].value = btn.dataset.id;
            editForm.elements["name"].value = btn.dataset.name;
            editForm.elements["active"].checked = btn.dataset.active === "true";
            editForm.elements["height"].value = btn.dataset.height;
            editForm.elements["countryName"].value = btn.dataset.country;
        }
    });

    if (editForm) {
        editForm.addEventListener("submit", async (e) => {
            e.preventDefault();
            const id = editForm.elements["id"].value;
            const athleteData = {
                name: editForm.elements["name"].value,
                active: editForm.elements["active"].checked,
                height: parseFloat(editForm.elements["height"].value),
                countryName: editForm.elements["countryName"].value
            };

            const response = await fetch(`/api/athletes/${id}`, {
                method: "PATCH",
                headers: { 
                    "Content-Type": "application/json",
                    [csrfHeader]: csrfToken 
                },
                body: JSON.stringify(athleteData)
            });

            if (response.ok) {
                const updatedAthlete = await response.json();
                const oldCol = document.getElementById(`athlete-col-${id}`);
                oldCol.outerHTML = renderAthleteCard(updatedAthlete);
                bootstrap.Modal.getInstance(document.getElementById('editAthleteModal')).hide();
            } else if (response.status === 400) {
                const errors = await response.json();
                alert("Validation Failed: " + JSON.stringify(errors));
            } else {
                alert("Error updating athlete.");
            }
        });
    }
    athletesContainer.addEventListener("click", async (e) => {
        if (e.target.classList.contains("delete-athlete-btn")) {
            const id = e.target.dataset.id;
            const name = e.target.dataset.name;
            if (confirm(`Are you sure you want to delete ${name}?`)) {
                const response = await fetch(`/api/athletes/${id}`, { 
                    method: "DELETE",
                    headers: {
                        [csrfHeader]: csrfToken
                    }
                });

                if (response.ok) {
                    document.getElementById(`athlete-col-${id}`).remove();
                } else {
                    alert("Error deleting athlete.");
                }
            }
        }
    });
    if (countryFilterBtn) {
        countryFilterBtn.addEventListener("click", async () => {
            const countryValue = countryFilterInput.value;
            const response = await fetch(`/api/athletes?country=${encodeURIComponent(countryValue)}`);
            if (response.ok) {
                const athletes = await response.json();
                athletesContainer.innerHTML = athletes.map(renderAthleteCard).join('');
            }
        });
    }
});
