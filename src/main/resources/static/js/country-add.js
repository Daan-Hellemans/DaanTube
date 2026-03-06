document.addEventListener('DOMContentLoaded', () => {
    const form = document.getElementById('addCountryForm');

    form.addEventListener('submit', async function (e) {
        e.preventDefault();

        const formData = new FormData(form);

        try {
            const response = await fetch('/api/countries', {
                method: 'POST',
                body: formData
            });

            if (!response.ok) throw new Error('Failed to add country');

            const newCountry = await response.json();
            const container = document.getElementById('countriesContainer');
            const col = document.createElement('div');
            col.className = 'col';
            col.id = 'country-' + newCountry.id;
            col.innerHTML = `
                <div class="card h-100 shadow-sm">
                    <img src="${newCountry.image || '/images/Unknown_country.png'}"
                         class="card-img-top"
                         alt="Country Image"
                         style="height: 180px; object-fit: cover;">
                    <div class="card-body">
                        <h5 class="card-title">${newCountry.name}</h5>
                        <p class="card-text">
                            <strong>Population:</strong> ${newCountry.populationInMillion}M<br>
                            <strong>Continent:</strong> ${newCountry.continent}<br>
                            <small>Total Athletes: ${newCountry.athletes.length}</small>
                        </p>
                        <a href="/countries/${newCountry.id}" class="btn btn-outline-primary w-100">
                            Details
                        </a>
                    </div>
                </div>
            `;
            container.prepend(col);

            form.reset();
        } catch (err) {
            alert(err.message);
        }
    });
});