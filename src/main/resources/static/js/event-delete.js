document.addEventListener("DOMContentLoaded", function () {
    document.addEventListener("click", function (event) {
        const button = event.target.closest(".delete-sport-btn");
        if (!button) return;

        const sportId = button.dataset.id;
        const sportName = button.dataset.name || "this sport event";

        if (!confirm(`Are you sure you want to delete ${sportName}?`)) return;

        const csrfTokenMeta = document.querySelector("meta[name='_csrf']");
        const csrfHeaderMeta = document.querySelector("meta[name='_csrf_header']");
        
        const headers = {};
        if (csrfTokenMeta && csrfHeaderMeta) {
            headers[csrfHeaderMeta.getAttribute("content")] = csrfTokenMeta.getAttribute("content");
        }

        fetch(`/api/olympicevents/${sportId}`, {
            method: "DELETE",
            headers: headers
        })
            .then(response => {
                if (response.status === 204) {
                    const card = document.getElementById(`sport-col-${sportId}`);
                    if (card) card.remove();
                } else {
                    alert("Failed to delete sport event.");
                }
            })
            .catch(error => {
                console.error("Delete error:", error);
                alert("An error occurred while deleting.");
            });
    });
});