document.addEventListener('DOMContentLoaded', () => {
    const form = document.getElementById('reviewForm');

    if (!form) return;

    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        const materialId = form.dataset.materialId;
        const csrfToken = form.querySelector('input[name="_csrf"]').value;
        const errBox = document.getElementById('reviewError');
        errBox.style.display = 'none';

        const data = {
            rating: parseInt(form.rating.value),
            comment: form.comment.value
        };

        try {
            const resp = await fetch(`/api/materials/${materialId}/reviews`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'X-Requested-With': 'XMLHttpRequest',
                    'X-XSRF-TOKEN': csrfToken
                },
                body: JSON.stringify(data)
            });

            const json = await resp.json();
            if (!resp.ok) {
                errBox.textContent = json.error || 'Ошибка';
                errBox.style.display = 'block';
                return;
            }

            const list = document.getElementById('reviewList');
            const div = document.createElement('div');
            div.className = 'review';
            div.innerHTML = `<strong>${json.reviewerName}</strong> — ${json.rating}/5<p>${json.comment ?? ''}</p>`;
            list.prepend(div);
            form.reset();

        } catch (err) {
            errBox.textContent = 'Ошибка сети';
            errBox.style.display = 'block';
        }
    });
});