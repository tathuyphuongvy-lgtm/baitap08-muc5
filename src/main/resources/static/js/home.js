'use strict';

(() => {
    const api = window.CatalogApi;
    const ui = window.CatalogUi;
    const filter = document.getElementById('category-filter');
    const grid = document.getElementById('product-grid');
    const status = document.getElementById('home-status');
    const title = document.getElementById('collection-title');
    const count = document.getElementById('product-count');
    let requestNumber = 0;

    function text(tag, className, value) {
        const element = document.createElement(tag);
        element.className = className;
        element.textContent = value;
        return element;
    }

    function card(product) {
        const article = document.createElement('article');
        article.className = 'product-card';
        const photo = ui.image(product.images, product.productName, 'card-image');
        if (photo) {
            article.append(photo);
        }
        const content = document.createElement('div');
        content.className = 'card-content';
        content.append(
            text('span', 'card-category', product.category.categoryName),
            text('h3', '', product.productName)
        );
        if (product.description) {
            content.append(text('p', 'card-description', product.description));
        }
        const bottom = document.createElement('div');
        bottom.className = 'card-bottom';
        const availability = product.active
            ? product.quantity > 0 ? ui.number.format(product.quantity) + ' trong kho' : 'Hết hàng'
            : 'Ngừng bán';
        bottom.append(text('strong', 'card-price', ui.currency.format(product.price)),
            text('span', 'stock', availability));
        content.append(bottom);
        article.append(content);
        return article;
    }

    function render(products) {
        grid.replaceChildren(...products.map(card));
        count.textContent = ui.number.format(products.length) + ' sản phẩm';
        status.hidden = products.length > 0;
        status.textContent = 'Danh mục này chưa có sản phẩm.';
        status.classList.remove('error');
    }

    function showError(error) {
        status.hidden = false;
        status.textContent = error.message;
        status.classList.add('error');
    }

    filter.addEventListener('change', async () => {
        const token = ++requestNumber;
        const id = filter.value;
        title.textContent = id ? filter.selectedOptions[0].text : 'Tất cả sản phẩm';
        status.hidden = false;
        status.textContent = 'Đang tải sản phẩm…';
        status.classList.remove('error');
        grid.replaceChildren();
        count.textContent = '';
        try {
            const products = await api.products(id);
            if (token === requestNumber) {
                render(products);
            }
        } catch (error) {
            if (token === requestNumber) {
                showError(error);
            }
        }
    });

    api.home().then(({ categories, products }) => {
        ui.options(filter, categories, 'Tất cả danh mục');
        filter.disabled = false;
        render(products);
    }).catch(showError);
})();
