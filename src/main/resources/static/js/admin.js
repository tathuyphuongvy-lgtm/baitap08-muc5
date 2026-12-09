'use strict';

(() => {
    const api = window.CatalogApi;
    const ui = window.CatalogUi;
    const resource = document.body.dataset.resource;
    const isProduct = resource === 'product';
    const noun = isProduct ? 'sản phẩm' : 'danh mục';
    const byId = (id) => document.getElementById(id);
    const tableMessage = byId('table-message');
    const table = byId('rows');
    const search = byId('search-form');
    const keywordInput = byId('keyword');
    const pageSize = byId('page-size');
    const previous = byId('prev');
    const next = byId('next');
    const status = byId('status');
    const editor = byId('editor');
    const form = byId('editor-form');
    const fields = form.elements;
    const deletion = byId('delete-dialog');
    const editorError = byId('editor-error');
    const deleteError = byId('delete-error');
    const state = { keyword: '', page: 0, size: Number(pageSize.value), totalPages: 0, pending: 0 };
    let editingId = null;
    let deletingId = null;
    let openSequence = 0;
    let saving = false;
    let removing = false;

    function message(element, text, error = false) {
        element.hidden = !text;
        element.classList.toggle('error', error);
        element.textContent = text;
    }

    function cell(row, value, className) {
        const result = row.insertCell();
        result.textContent = value;
        if (className) {
            result.className = className;
        }
        return result;
    }

    function action(label, css, name, handler) {
        const button = document.createElement('button');
        button.type = 'button';
        button.className = 'button compact ' + css;
        button.textContent = label;
        button.setAttribute('aria-label', label + ' ' + name);
        button.addEventListener('click', handler);
        return button;
    }

    function row(item) {
        const result = document.createElement('tr');
        const name = isProduct ? item.productName : item.categoryName;
        cell(result, '#' + item.id, 'muted id-cell');
        const nameCell = cell(result, '', 'name-cell');
        const group = document.createElement('span');
        group.className = 'name-group';
        const img = ui.image(isProduct ? item.images : item.icon, '', 'thumbnail');
        if (img) {
            group.append(img);
        }
        const label = document.createElement('strong');
        label.textContent = name;
        group.append(label);
        nameCell.append(group);
        if (isProduct) {
            cell(result, item.category.categoryName);
            cell(result, ui.currency.format(item.price), 'number price');
            cell(result, ui.number.format(item.quantity), 'number');
            const badge = document.createElement('span');
            badge.className = 'pill ' + (item.active ? 'active' : 'inactive');
            badge.textContent = item.active ? 'Đang bán' : 'Ngừng bán';
            cell(result, '').append(badge);
        }
        const controls = cell(result, '', 'actions');
        controls.append(
            action('Sửa', '', name, () => openEditor(item.id)),
            action('Xóa', 'delete-button', name, () => openDelete(item.id, name))
        );
        return result;
    }

    function render(page) {
        table.replaceChildren(...page.items.map(row));
        message(tableMessage, page.items.length ? '' : state.keyword ? 'Không có kết quả phù hợp.' : 'Chưa có ' + noun + '.');
        state.totalPages = page.totalPages;
        previous.disabled = state.page <= 0;
        next.disabled = state.page + 1 >= state.totalPages;
        byId('page-number').textContent = (state.page + 1) + ' / ' + Math.max(1, state.totalPages);
        const first = state.page * state.size + 1;
        const last = first + page.items.length - 1;
        byId('results').textContent = page.items.length
            ? ui.number.format(first) + '–' + ui.number.format(last) + ' / ' + ui.number.format(page.totalElements)
            : '0 kết quả';
    }

    async function load() {
        const token = ++state.pending;
        previous.disabled = true;
        next.disabled = true;
        table.replaceChildren();
        byId('results').textContent = '';
        message(tableMessage, 'Đang tải dữ liệu…');
        try {
            let result = await api.search(resource, state.keyword, state.page, state.size);
            if (token !== state.pending) {
                return;
            }
            const lastPage = Math.max(0, result.totalPages - 1);
            if (state.page > lastPage) {
                state.page = lastPage;
                result = await api.search(resource, state.keyword, state.page, state.size);
            }
            if (token === state.pending) {
                render(result);
            }
        } catch (error) {
            if (token === state.pending) {
                message(tableMessage, error.message, true);
            }
        }
    }

    async function openEditor(id = null) {
        const sequence = ++openSequence;
        message(status, '');
        try {
            const [item, categories] = await Promise.all([
                id == null ? null : api.detail(resource, id),
                isProduct ? api.categories() : []
            ]);
            if (sequence !== openSequence) {
                return;
            }
            form.reset();
            message(editorError, '');
            editingId = id;
            byId('editor-title').textContent = (id == null ? 'Thêm ' : 'Sửa ') + noun;
            const currentImage = item ? (isProduct ? item.images : item.icon) : null;
            fields.namedItem('name').value = item ? (isProduct ? item.productName : item.categoryName) : '';
            fields.imageUrl.value = currentImage?.startsWith('/media/') ? '' : currentImage || '';
            const attachmentHint = byId('current-image');
            if (attachmentHint) {
                attachmentHint.hidden = !currentImage?.startsWith('/media/');
                byId('remove-image-field').hidden = !currentImage;
            }
            if (isProduct) {
                ui.options(fields.categoryId, categories, 'Chọn danh mục');
                fields.categoryId.value = item?.category.id ?? '';
                fields.price.value = item?.price ?? '';
                fields.quantity.value = item?.quantity ?? 0;
                fields.discount.value = item?.discount ?? 0;
                fields.description.value = item?.description ?? '';
                fields.active.checked = item?.active ?? true;
                if (!categories.length) {
                    message(editorError, 'Hãy tạo ít nhất một danh mục trước khi thêm sản phẩm.', true);
                }
            }
            byId('save').disabled = isProduct && !categories.length;
            editor.showModal();
        } catch (error) {
            if (sequence === openSequence) {
                message(status, error.message, true);
            }
        }
    }

    function openDelete(id, name) {
        ++openSequence;
        deletingId = id;
        byId('delete-name').textContent = name;
        message(deleteError, '');
        deletion.showModal();
    }

    function formInput() {
        const name = fields.namedItem('name').value.trim();
        const url = fields.imageUrl.value.trim() || null;
        const input = isProduct ? {
            productName: name, categoryId: fields.categoryId.value,
            price: Number(fields.price.value), quantity: Number(fields.quantity.value),
            discount: Number(fields.discount.value), description: fields.description.value,
            active: fields.active.checked, images: url
        } : { categoryName: name, icon: url };
        if (fields.removeImage) {
            input.removeImage = fields.removeImage.checked;
            if (input.removeImage) {
                input[isProduct ? 'images' : 'icon'] = null;
            }
        }
        return input;
    }

    form.addEventListener('submit', async (event) => {
        event.preventDefault();
        if (saving) {
            return;
        }
        saving = true;
        byId('save').disabled = true;
        message(editorError, '');
        try {
            await api.save(resource, editingId, formInput(), fields.attachment?.files[0]);
            const created = editingId == null;
            editor.close();
            message(status, (created ? 'Đã thêm ' : 'Đã cập nhật ') + noun + '.');
            await load();
        } catch (error) {
            message(editorError, error.message, true);
        } finally {
            saving = false;
            byId('save').disabled = false;
        }
    });

    byId('delete-form').addEventListener('submit', async (event) => {
        event.preventDefault();
        if (removing) {
            return;
        }
        removing = true;
        byId('confirm-delete').disabled = true;
        message(deleteError, '');
        try {
            await api.remove(resource, deletingId);
            deletion.close();
            message(status, 'Đã xóa ' + noun + '.');
            await load();
        } catch (error) {
            message(deleteError, error.message, true);
        } finally {
            removing = false;
            byId('confirm-delete').disabled = false;
        }
    });

    function close(dialog, busy) {
        if (!busy) {
            dialog.close();
        }
    }

    byId('create').addEventListener('click', () => openEditor());
    byId('close-dialog').addEventListener('click', () => close(editor, saving));
    byId('cancel').addEventListener('click', () => close(editor, saving));
    byId('cancel-delete').addEventListener('click', () => close(deletion, removing));
    editor.addEventListener('cancel', (event) => { if (saving) event.preventDefault(); });
    deletion.addEventListener('cancel', (event) => { if (removing) event.preventDefault(); });

    search.addEventListener('submit', (event) => {
        event.preventDefault();
        state.keyword = keywordInput.value.trim();
        state.page = 0;
        byId('clear-search').hidden = !state.keyword;
        load();
    });
    keywordInput.addEventListener('search', () => {
        if (!keywordInput.value && state.keyword) {
            search.requestSubmit();
        }
    });
    byId('clear-search').addEventListener('click', () => {
        keywordInput.value = '';
        search.requestSubmit();
    });
    pageSize.addEventListener('change', () => {
        state.size = Number(pageSize.value);
        state.page = 0;
        load();
    });
    previous.addEventListener('click', () => {
        state.page -= 1;
        load();
    });
    next.addEventListener('click', () => {
        state.page += 1;
        load();
    });

    load();
})();
