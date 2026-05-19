import confetti from 'canvas-confetti'
import { getCsrfHeaders } from './csrf.js'

const form = document.getElementById('addCountryForm')

if (form) {
    form.addEventListener('submit', async function(e) {
        e.preventDefault()

        const formData = new FormData(form)

        try {
            const response = await fetch('/api/countries', {
                method: 'POST',
                headers: getCsrfHeaders(),
                body: formData
            })

            if (!response.ok) {
                throw new Error('Failed to add country')
            }

            const newCountry = await response.json()
            const container = document.getElementById('countriesContainer')
            const col = document.createElement('div')
            col.className = 'col'
            col.id = 'country-' + newCountry.id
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
                            <small>Total Athletes: ${newCountry.athletes ? newCountry.athletes.length : 0}</small>
                        </p>
                        <a href="/countries/${newCountry.id}" class="btn btn-outline-primary w-100 mb-2">
                             Details
                        </a>
                        <button class="btn btn-danger w-100 delete-country-btn"
                                data-id="${newCountry.id}"
                                data-name="${newCountry.name}">
                            Delete
                        </button>
                    </div>
                </div>
            `
            if (container) {
                container.prepend(col)
            }

            form.reset()

            confetti({
                particleCount: 80,
                spread: 60,
                origin: { y: 0.6 }
            })
        } catch (err) {
            alert(err.message)
        }
    })
}

document.addEventListener('click', function(event) {
    const button = event.target.closest('.delete-country-btn')
    if (!button) {
        return
    }

    const countryId = button.dataset.id
    const countryName = button.dataset.name || 'this country'

    if (!confirm(`Are you sure you want to delete ${countryName}?`)) {
        return
    }

    fetch(`/api/countries/${countryId}`, {
        method: 'DELETE',
        headers: getCsrfHeaders()
    })
        .then(response => {
            if (response.status === 204) {
                const card = document.getElementById(`country-${countryId}`)
                if (card) {
                    card.remove()
                }

                if (window.location.pathname === `/countries/${countryId}`) {
                    window.location.href = '/countries'
                }
            } else if (response.status === 403) {
                alert('You are not authorized to delete this country.')
            } else {
                alert('Failed to delete country.')
            }
        })
        .catch(error => {
            console.error('Delete error:', error)
            alert('An error occurred while deleting the country.')
        })
})
