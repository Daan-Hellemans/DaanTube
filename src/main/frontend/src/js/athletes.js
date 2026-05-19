import * as bootstrap from 'bootstrap'
import confetti from 'canvas-confetti'
import flatpickr from 'flatpickr'
import Joi from 'joi'
import { getCsrfHeaders } from './csrf.js'

const birthDateInput = document.getElementById('add-birthDate')
if (birthDateInput) {
    flatpickr(birthDateInput, {
        dateFormat: 'Y-m-d',
        maxDate: 'today'
    })
}

const athletesContainer = document.getElementById('athletes-container')
const addForm = document.getElementById('addAthleteForm')
const editForm = document.getElementById('editAthleteForm')
const countryFilterInput = document.getElementById('countryFilter')
const countryFilterBtn = document.getElementById('countryFilterBtn')

const renderAthleteCard = (athlete) => {
    return `
        <div class="col" id="athlete-col-${athlete.id}">
            <div class="card h-100 shadow-sm position-relative">
                <img src="${
        athlete.picture && athlete.picture.trim() !== '' ? athlete.picture : '/images/Unknown_person.jpg'
    }"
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
                    <p class="card-text mb-1"><strong>Height:</strong> ${
        athlete.height ? athlete.height.toFixed(2) : '0.00'
    } m</p>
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
    `
}

const athleteSchema = Joi.object({
    name: Joi.string().min(2).max(50).required().messages({
        'string.empty': 'Name cannot be empty.',
        'string.min': 'Name must be at least 2 characters.',
        'string.max': 'Name cannot exceed 50 characters.',
        'any.required': 'Name is a required field.'
    }),
    birthDate: Joi.date().raw().required().messages({
        'any.required': 'Birth Date is a required field.',
        'date.base': 'Please select a valid birth date.'
    }),
    height: Joi.number().min(0.5).max(3.0).required().messages({
        'number.base': 'Height must be a valid number.',
        'number.min': 'Height must be at least 0.5m.',
        'number.max': 'Height cannot exceed 3.0m.',
        'any.required': 'Height is a required field.'
    }),
    countryName: Joi.string().allow('').max(50).messages({
        'string.max': 'Country Name cannot exceed 50 characters.'
    }),
    active: Joi.boolean().required()
})

const dismissModal = (modalId) => {
    const modalEl = document.getElementById(modalId)
    if (!modalEl) return

    const closeBtn = modalEl.querySelector('[data-bs-dismiss="modal"]')
    if (closeBtn) {
        closeBtn.click()
    } else {
        const modal = bootstrap.Modal.getInstance(modalEl)
        if (modal) {
            modal.hide()
        }
    }

    setTimeout(() => {
        document.querySelectorAll('.modal-backdrop').forEach(el => el.remove())
        document.body.classList.remove('modal-open')
        document.body.style.overflow = ''
        document.body.style.paddingRight = ''
    }, 350)
}
const clearValidationErrors = (form) => {
    form.querySelectorAll('.invalid-feedback').forEach(el => el.remove())
    form.querySelectorAll('.form-control, .form-check-input').forEach(el => {
        el.classList.remove('is-invalid')
    })
}

const displayValidationErrors = (form, errorDetails) => {
    clearValidationErrors(form)
    errorDetails.forEach(err => {
        const fieldName = err.path[0]
        const input = form.querySelector(`[name="${fieldName}"]`)
        if (input) {
            input.classList.add('is-invalid')
            const feedback = document.createElement('div')
            feedback.className = 'invalid-feedback'
            feedback.textContent = err.message
            input.parentNode.appendChild(feedback)
        }
    })
}

if (addForm) {
    addForm.addEventListener('submit', async (e) => {
        e.preventDefault()

        const formData = new FormData(addForm)
        const athleteData = {
            name: formData.get('name'),
            active: formData.get('active') === 'on' || formData.get('active') === 'true',
            birthDate: formData.get('birthDate'),
            height: formData.get('height') ? parseFloat(formData.get('height')) : '',
            countryName: formData.get('countryName')
        }

        const { error } = athleteSchema.validate(athleteData, { abortEarly: false })
        if (error) {
            displayValidationErrors(addForm, error.details)
            return
        }

        clearValidationErrors(addForm)

        const submitData = new FormData()
        submitData.append('name', athleteData.name)
        submitData.append('active', athleteData.active ? 'true' : 'false')
        submitData.append('birthDate', athleteData.birthDate)
        submitData.append('height', athleteData.height)
        submitData.append('countryName', athleteData.countryName)

        const fileInput = addForm.querySelector('input[type="file"]')
        if (fileInput && fileInput.files[0]) {
            submitData.append('pictureFile', fileInput.files[0])
        }

        const response = await fetch('/api/athletes', {
            method: 'POST',
            headers: getCsrfHeaders(),
            body: submitData
        })

        if (response.ok) {
            const newAthlete = await response.json()
            if (athletesContainer) {
                athletesContainer.insertAdjacentHTML('beforeend', renderAthleteCard(newAthlete))
            }
            dismissModal('addAthleteModal')
            addForm.reset()
            confetti({
                particleCount: 80,
                spread: 60,
                origin: { y: 0.6 }
            })
        } else if (response.status === 400) {
            const errors = await response.json()
            alert('Server Validation Failed: ' + JSON.stringify(errors))
        } else {
            alert('Error adding athlete.')
        }
    })
}
if (athletesContainer) {
    athletesContainer.addEventListener('click', (e) => {
        if (e.target.classList.contains('edit-athlete-btn')) {
            const btn = e.target
            editForm.elements['id'].value = btn.dataset.id
            editForm.elements['name'].value = btn.dataset.name
            editForm.elements['active'].checked = btn.dataset.active === 'true'
            editForm.elements['height'].value = btn.dataset.height
            
            editForm.elements['countryName'].value = btn.dataset.country || ''
        }
    })
}
if (editForm) {
    editForm.addEventListener('submit', async (e) => {
        e.preventDefault()
        const id = editForm.elements['id'].value
        const athleteData = {
            name: editForm.elements['name'].value,
            active: editForm.elements['active'].checked,
            height: parseFloat(editForm.elements['height'].value),
            countryName: editForm.elements['countryName'].value
        }

        const submitData = new FormData()
        submitData.append('name', athleteData.name)
        submitData.append('active', athleteData.active ? 'true' : 'false')
        submitData.append('height', athleteData.height)
        submitData.append('countryName', athleteData.countryName)

        const fileInput = editForm.querySelector('input[type="file"]')
        if (fileInput && fileInput.files[0]) {
            submitData.append('pictureFile', fileInput.files[0])
        }

        const response = await fetch(`/api/athletes/${id}`, {
            method: 'POST',
            headers: getCsrfHeaders(),
            body: submitData
        })

        if (response.ok) {
            const updatedAthlete = await response.json()
            const oldCol = document.getElementById(`athlete-col-${id}`)
            if (oldCol) {
                oldCol.outerHTML = renderAthleteCard(updatedAthlete)
            }
            dismissModal('editAthleteModal')
            confetti({
                particleCount: 50,
                spread: 40,
                origin: { y: 0.6 }
            })
        } else if (response.status === 400) {
            const errors = await response.json()
            alert('Server Validation Failed: ' + JSON.stringify(errors))
        } else {
            alert('Error updating athlete.')
        }
    })
}

document.addEventListener('click', async (e) => {
    const button = e.target.closest('.delete-athlete-btn')
    if (!button) {
        return
    }

    const id = button.dataset.id
    const name = button.dataset.name || 'this athlete'
    if (confirm(`Are you sure you want to delete ${name}?`)) {
        try {
            const response = await fetch(`/api/athletes/${id}`, {
                method: 'DELETE',
                headers: getCsrfHeaders()
            })

            if (response.ok || response.status === 204) {
                const col = document.getElementById(`athlete-col-${id}`)
                if (col) {
                    col.remove()
                }

                if (window.location.pathname === `/athletes/${id}`) {
                    window.location.href = '/athletes'
                }
            } else {
                alert('Error deleting athlete.')
            }
        } catch (err) {
            console.error('Deletion failed:', err)
        }
    }
})

if (countryFilterBtn) {
    countryFilterBtn.addEventListener('click', async () => {
        const countryValue = countryFilterInput.value
        const response = await fetch(`/api/athletes?country=${encodeURIComponent(countryValue)}`)
        if (response.ok) {
            const athletes = await response.json()
            if (athletesContainer) {
                athletesContainer.innerHTML = athletes.map(renderAthleteCard).join('')
            }
        }
    })
}

const setupAutocomplete = (inputId, suggestionsContainerClass) => {
    const input = document.getElementById(inputId)
    if (!input) return

    const container = input.parentNode.querySelector(`.${suggestionsContainerClass}`)
    if (!container) return

    const items = container.querySelectorAll('.country-suggestion-item')

    const filterSuggestions = () => {
        const query = input.value.toLowerCase().trim()
        let hasMatches = false

        items.forEach(item => {
            const text = item.textContent.toLowerCase()

            if (text.includes(query)) {
                item.style.setProperty('display', 'block', 'important')
                hasMatches = true
            } else {
                item.style.setProperty('display', 'none', 'important')
            }
        })

        if (hasMatches && query.length > 0) {
            container.classList.remove('d-none')
        } else {
            container.classList.add('d-none')
        }
    }

    input.addEventListener('input', filterSuggestions)
    
    input.addEventListener('focus', () => {
        const query = input.value.trim().toLowerCase()
        items.forEach(item => {
            const text = item.textContent.toLowerCase()
            if (query.length === 0 || text.includes(query)) {
                item.style.setProperty('display', 'block', 'important')
            } else {
                item.style.setProperty('display', 'none', 'important')
            }
        })
        container.classList.remove('d-none')
    })

    items.forEach(item => {
        item.addEventListener('click', (e) => {
            e.preventDefault()
            const value = item.dataset.value
            input.value = value
            container.classList.add('d-none')
        })
    })

    document.addEventListener('click', (e) => {
        if (!input.contains(e.target) && !container.contains(e.target)) {
            container.classList.add('d-none')
        }
    })
}

setupAutocomplete('add-countryName', 'country-suggestions')
setupAutocomplete('edit-countryName', 'country-suggestions')
