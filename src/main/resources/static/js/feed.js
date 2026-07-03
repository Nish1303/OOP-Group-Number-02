/**
 * Like / unlike toggle via AJAX (fetch) - updates the count without
 * a full page reload, as required by the assignment.
 */
document.addEventListener('DOMContentLoaded', () => {
    const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;

    document.querySelectorAll('.like-btn').forEach((button) => {
        button.addEventListener('click', async () => {
            const postId = button.dataset.postId;
            button.disabled = true;
            try {
                const headers = {};
                if (csrfToken && csrfHeader) {
                    headers[csrfHeader] = csrfToken;
                }
                const response = await fetch(`/api/posts/${postId}/like`, {
                    method: 'POST',
                    headers,
                });
                if (!response.ok) {
                    throw new Error(`Request failed with status ${response.status}`);
                }
                const data = await response.json();

                // Update button state
                button.classList.toggle('liked', data.liked);
                button.querySelector('.like-icon').innerHTML = data.liked ? '&#10084;' : '&#9825;';
                button.querySelector('.like-label').textContent = data.liked ? 'Liked' : 'Like';

                // Update like count next to the button
                const countEl = button
                    .closest('.post-footer')
                    .querySelector('.like-count-number');
                countEl.textContent = data.likeCount;
            } catch (err) {
                console.error('Could not toggle like:', err);
                alert('Something went wrong while updating the like. Please try again.');
            } finally {
                button.disabled = false;
            }
        });
    });
});
