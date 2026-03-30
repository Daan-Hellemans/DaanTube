document.addEventListener("DOMContentLoaded", function () {

    document.addEventListener("click", function (event) {

        const button = event.target.closest(".delete-country-btn");
        if (!button) return;

        const countryId = button.dataset.id;
        const countryName = button.dataset.name || "this country";

        if (!confirm(`Are you sure you want to delete ${countryName}?`)) {
            return;
        }

        const csrfTokenMeta = document.querySelector("meta[name='_csrf']");
        const csrfHeaderMeta = document.querySelector("meta[name='_csrf_header']");
        
        const headers = {};
        if (csrfTokenMeta && csrfHeaderMeta) {
            headers[csrfHeaderMeta.getAttribute("content")] = csrfTokenMeta.getAttribute("content");
        }

        fetch(`/api/countries/${countryId}`, {
            method: "DELETE",
            headers: headers
        })
            .then(response => {

                if (response.status === 204) {
                    const card = document.getElementById(`country-${countryId}`);
                    if (card) card.remove();

                } else if (response.status === 403) {
                    alert("You are not authorized to delete this country.");
                } else {
                    alert("Failed to delete country.");
                }

            })
            .catch(error => {
                console.error("Delete error:", error);
                alert("An error occurred while deleting the country.");
            });

    });

});