document.addEventListener("DOMContentLoaded", function () {

    document.addEventListener("click", function (event) {

        const button = event.target.closest(".delete-athlete-btn");
        if (!button) return;

        const athleteId = button.dataset.id;
        const athleteName = button.dataset.name || "this athlete";

        if (!confirm(`Are you sure you want to delete ${athleteName}?`)) {
            return;
        }

        fetch(`/api/athletes/${athleteId}`, {
            method: "DELETE"
        })
            .then(response => {

                if (response.status === 204) {

                    const card = document.getElementById(`athlete-col-${athleteId}`);

                    if (card) {
                        card.remove();
                    }

                } else {
                    alert("Failed to delete athlete.");
                }

            })
            .catch(error => {
                console.error("Delete error:", error);
            });

    });

});