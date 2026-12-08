<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="uk">
<head>
    <meta charset="UTF-8">
    <title>Система обліку підписок</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 30px; }
        input, button { margin: 5px; padding: 8px; }
        table { border-collapse: collapse; margin-top: 15px; width: 100%; }
        th, td { border: 1px solid #aaa; padding: 8px; text-align: left; }
    </style>
</head>
<body>
<h1>Система обліку підписок</h1>
<p>Додавання, перегляд, редагування та видалення записів.</p>
<form id="recordForm">
    <input id="id" type="hidden">
    <input id="username" placeholder="Ім'я користувача" required>
    <input id="type" placeholder="Тип підписки" required>
    <input id="date" type="date" required>
    <button type="submit">Зберегти</button>
    <button type="button" onclick="clearForm()">Очистити</button>
</form>
<button onclick="loadRecords()">Оновити список</button>
<button onclick="loadStats()">Показати статистику</button>
<p id="stats"></p>
<table>
    <thead><tr><th>ID</th><th>Користувач</th><th>Тип</th><th>Дата завершення</th><th>Дії</th></tr></thead>
    <tbody id="rows"></tbody>
</table>
<script>
const api = 'api/records';

async function loadRecords() {
    const response = await fetch(api + '?format=json');
    const data = await response.json();
    const rows = document.getElementById('rows');
    rows.innerHTML = '';
    data.forEach(r => {
        const tr = document.createElement('tr');
        [r.id, r.username, r.subscriptionType, r.endDate].forEach(v => {
            const td = document.createElement('td');
            td.textContent = v;
            tr.appendChild(td);
        });
        const actions = document.createElement('td');
        const edit = document.createElement('button');
        edit.textContent = 'Редагувати';
        edit.onclick = () => {
            document.getElementById('id').value = r.id;
            document.getElementById('username').value = r.username;
            document.getElementById('type').value = r.subscriptionType;
            document.getElementById('date').value = r.endDate;
        };
        const del = document.createElement('button');
        del.textContent = 'Видалити';
        del.onclick = async () => {
            await fetch(api + '?id=' + r.id, {method:'DELETE'});
            loadRecords();
        };
        actions.append(edit, del);
        tr.appendChild(actions);
        rows.appendChild(tr);
    });
}

document.getElementById('recordForm').addEventListener('submit', async e => {
    e.preventDefault();
    const id = document.getElementById('id').value;
    const item = {
        id: id ? Number(id) : 0,
        username: document.getElementById('username').value,
        subscriptionType: document.getElementById('type').value,
        endDate: document.getElementById('date').value
    };
    const response = await fetch(api, {
        method: id ? 'PUT' : 'POST',
        headers: {'Content-Type':'application/json'},
        body: JSON.stringify(item)
    });
    if (!response.ok) alert('Не вдалося зберегти запис');
    clearForm();
    loadRecords();
});

async function loadStats() {
    const response = await fetch(api + '?stats=true');
    const s = await response.json();
    document.getElementById('stats').textContent =
        `Усього підписок: ${s.totalSubscriptions}; різних типів: ${s.distinctTypes}; завершуються протягом 30 днів: ${s.endingWithin30Days}.`;
}
function clearForm() { document.getElementById('recordForm').reset(); document.getElementById('id').value = ''; }
loadRecords();
</script>
</body>
</html>
