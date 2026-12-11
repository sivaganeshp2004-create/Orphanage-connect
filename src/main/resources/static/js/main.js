document.addEventListener('DOMContentLoaded', () => {

    // 1. Copy to Clipboard for UPI ID
    const copyBtns = document.querySelectorAll('.btn-copy-upi');
    copyBtns.forEach(btn => {
        btn.addEventListener('click', () => {
            const upiId = btn.getAttribute('data-upi');
            if (upiId) {
                navigator.clipboard.writeText(upiId).then(() => {
                    const originalHtml = btn.innerHTML;
                    btn.innerHTML = '<i class="bi bi-check-lg"></i> Copied!';
                    btn.classList.add('btn-success');
                    btn.classList.remove('btn-outline-secondary');

                    setTimeout(() => {
                        btn.innerHTML = originalHtml;
                        btn.classList.remove('btn-success');
                        btn.classList.add('btn-outline-secondary');
                    }, 2000);
                }).catch(err => {
                    console.error('Failed to copy UPI: ', err);
                });
            }
        });
    });

    // 2. Real-time District Search Filter on /districts
    const districtSearchInput = document.getElementById('districtSearchInput');
    if (districtSearchInput) {
        const districtCards = document.querySelectorAll('.district-grid-item');
        districtSearchInput.addEventListener('input', (e) => {
            const query = e.target.value.toLowerCase().trim();
            let matches = 0;
            districtCards.forEach(card => {
                const districtName = card.getAttribute('data-district-name').toLowerCase();
                if (districtName.includes(query)) {
                    card.style.display = '';
                    matches++;
                } else {
                    card.style.display = 'none';
                }
            });

            const noResults = document.getElementById('noDistrictsFound');
            if (noResults) {
                noResults.style.display = matches === 0 ? 'block' : 'none';
            }
        });
    }

    // 3. Image preview on orphanage submission
    const qrInput = document.getElementById('qrCodeImage');
    const qrPreview = document.getElementById('qrCodePreview');
    if (qrInput && qrPreview) {
        qrInput.addEventListener('change', () => {
            const file = qrInput.files[0];
            if (file) {
                const reader = new FileReader();
                reader.onload = (e) => {
                    qrPreview.src = e.target.result;
                    qrPreview.style.display = 'block';
                };
                reader.readAsDataURL(file);
            }
        });
    }
});
