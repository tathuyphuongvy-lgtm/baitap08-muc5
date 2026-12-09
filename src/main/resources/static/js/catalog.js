'use strict';

window.CatalogUi = (() => {
    const currency = new Intl.NumberFormat('vi-VN', {
        style: 'currency', currency: 'VND', maximumFractionDigits: 2
    });
    const number = new Intl.NumberFormat('vi-VN');

    function image(url, alt, className) {
        if (!url) {
            return null;
        }
        const img = document.createElement('img');
        img.src = url;
        img.alt = alt;
        img.className = className;
        img.loading = 'lazy';
        img.addEventListener('error', () => img.remove(), { once: true });
        return img;
    }

    function options(select, categories, firstLabel) {
        const first = new Option(firstLabel, '');
        select.replaceChildren(first);
        for (const category of categories) {
            select.add(new Option(category.categoryName, category.id));
        }
    }

    return { currency, number, image, options };
})();
