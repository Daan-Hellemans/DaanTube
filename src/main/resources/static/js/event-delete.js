document.addEventListener("DOMContentLoaded", function () {
    document.addEventListener("click", function (event) {
        const button = event.target.closest(".delete-sport-btn");
        if (!button) return;

        const sportId = button.dataset.id;
        const sportName = button.dataset.name || "this sport event";

        if (!confirm(`Are you sure you want to delete ${sportName}?`)) return;

        fetch(`/api/olympicevents/${sportId}`, { method: "DELETE" })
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