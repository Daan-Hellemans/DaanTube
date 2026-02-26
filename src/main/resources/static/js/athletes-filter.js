document.addEventListener("DOMContentLoaded", () => {

    const filterBtn = document.getElementById("countryFilterBtn");
    const countryInput = document.getElementById("countryFilter");
    const container = document.getElementById("athletes-container");

    filterBtn.addEventListener("click", async () => {

        const countryValue = countryInput.value;

        const response = await fetch(`/api/athletes?country=${countryValue}`, {
            method: "GET",
            headers: {
                "Accept": "application/json"
            }
        });

        if (!response.ok) {
            alert("Error fetching athletes");
            return;
        }

        const athletes = await response.json();
        container.innerHTML = "";

        athletes.forEach(athlete => {

            const card = `
                <div class="col">
                    <div class="card h-100 shadow-sm">
                        <img src="${athlete.picture ?? '/images/Unknown_person.jpg'}"
                             class="card-img-top"
                             style="height: 200px; object-fit: cover;">
                        <div class="card-body">
                            <h5 class="card-title">${athlete.name}</h5>
                            <p><strong>ID:</strong> ${athlete.id}</p>
                            <p><strong>Active:</strong> 
                                <span class="${athlete.active ? 'text-success' : 'text-danger'}">
                                    ${athlete.active ? 'Yes' : 'No'}
                                </span>
                            </p>
                            <p><strong>Height:</strong> ${athlete.height}</p>
                            <p><strong>Country:</strong> 
                                ${athlete.country ? athlete.country.name : 'N/A'}
                            </p>
                        </div>
                        <div class="card-footer bg-transparent border-0">
                            <a href="/athletes/${athlete.id}"
                               class="btn btn-outline-primary w-100">
                               Details
                            </a>
                        </div>
                    </div>
                </div>
            `;

            container.innerHTML += card;
        });

    });

});