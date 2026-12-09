'use strict';

window.CatalogApi = (() => {
    const base = document.body.dataset.api;

    function ajax(options) {
        return new Promise((resolve, reject) => {
            $.ajax(options).done(resolve).fail((xhr) => {
                const payload = xhr.responseJSON;
                const message = payload?.errors?.[0]?.message || payload?.message ||
                    (xhr.status === 0 ? 'Không kết nối được với máy chủ.' : 'Yêu cầu thất bại (HTTP ' + xhr.status + ').');
                reject(new Error(message));
            });
        });
    }

    const categoryFields = 'id categoryName icon';
    const productFields = 'id productName price discount quantity active description images category { ' + categoryFields + ' }';
    const operations = {
        product: {
            fields: productFields, singular: 'product', type: 'Product', search: 'searchProducts'
        },
        category: {
            fields: categoryFields, singular: 'category', type: 'Category', search: 'searchCategories'
        }
    };

    async function request(query, variables = {}) {
        const result = await ajax({
            url: base, method: 'POST', contentType: 'application/json', dataType: 'json',
            data: JSON.stringify({ query, variables })
        });
        if (result.errors?.length) {
            throw new Error(result.errors[0].message);
        }
        return result.data;
    }

    return {
        async home() {
            return request('query Home { categories { ' + categoryFields + ' } products { ' + productFields + ' } }');
        },
        async products(categoryId) {
            if (categoryId === '') {
                const data = await request('query HomeProducts { products { ' + productFields + ' } }');
                return data.products;
            }
            const data = await request('query ByCategory($id: ID!) { productsByCategory(categoryId: $id) { ' +
                productFields + ' } }', { id: categoryId });
            return data.productsByCategory;
        },
        async categories() {
            const data = await request('query Categories { categories { ' + categoryFields + ' } }');
            return data.categories;
        },
        async search(resource, keyword, page, size) {
            const operation = operations[resource];
            const data = await request('query Search($keyword: String!, $page: Int!, $size: Int!) { ' +
                operation.search + '(keyword: $keyword, page: $page, size: $size) { ' +
                'items { ' + operation.fields + ' } page size totalPages totalElements } }', { keyword, page, size });
            return data[operation.search];
        },
        async detail(resource, id) {
            const operation = operations[resource];
            const field = operation.singular + 'ById';
            const data = await request('query Detail($id: ID!) { ' + field + '(id: $id) { ' +
                operation.fields + ' } }', { id: String(id) });
            return data[field];
        },
        async save(resource, id, input) {
            const operation = operations[resource];
            const creating = id == null;
            const field = (creating ? 'create' : 'update') + operation.type;
            const typeDef = (creating ? '' : '$id: ID!, ') + '$input: ' + operation.type + 'Input!';
            const args = (creating ? '' : 'id: $id, ') + operation.singular + ': $input';
            const variables = creating ? { input } : { input, id: String(id) };
            const data = await request('mutation Save(' + typeDef + ') { ' + field + '(' + args + ') { ' +
                operation.fields + ' } }', variables);
            return data[field];
        },
        async remove(resource, id) {
            const field = 'delete' + operations[resource].type;
            return request('mutation Delete($id: ID!) { ' + field + '(id: $id) }', { id: String(id) });
        }
    };
})();
