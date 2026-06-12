const API = location.port === "5050"
    ? "/api"
    : `${location.protocol === "file:" ? "http:" : location.protocol}//${location.hostname || "localhost"}:5050/api`;
const MONGOLIA_CENTER = [46.8625, 103.8467];
const state = {
    token: localStorage.getItem("rcm_token"),
    user: JSON.parse(localStorage.getItem("rcm_user") || "null"),
    map: null,
    liveLine: null,
    watchId: null,
    runStart: null,
    runTimer: null,
    points: [],
    distance: 0,
    territoryLayers: []
};

const els = {
    authPanel: document.getElementById("authPanel"),
    loginForm: document.getElementById("loginForm"),
    registerForm: document.getElementById("registerForm"),
    authStatus: document.getElementById("authStatus"),
    logoutButton: document.getElementById("logoutButton"),
    profilePanel: document.getElementById("profilePanel"),
    profileName: document.getElementById("profileName"),
    profileEmail: document.getElementById("profileEmail"),
    totalArea: document.getElementById("totalArea"),
    totalDistance: document.getElementById("totalDistance"),
    completedRuns: document.getElementById("completedRuns"),
    startRunButton: document.getElementById("startRunButton"),
    stopRunButton: document.getElementById("stopRunButton"),
    speedValue: document.getElementById("speedValue"),
    distanceValue: document.getElementById("distanceValue"),
    durationValue: document.getElementById("durationValue"),
    gpsStatus: document.getElementById("gpsStatus"),
    leaderboardList: document.getElementById("leaderboardList"),
    refreshButton: document.getElementById("refreshButton"),
    historyPanel: document.getElementById("historyPanel"),
    territoryHistory: document.getElementById("territoryHistory"),
    themeToggle: document.getElementById("themeToggle"),
    searchInput: document.getElementById("searchInput"),
    searchButton: document.getElementById("searchButton"),
    searchResults: document.getElementById("searchResults")
};

document.addEventListener("DOMContentLoaded", () => {
    initTheme();
    initMap();
    bindEvents();
    window.addEventListener("resize", resizeMap);
    window.addEventListener("orientationchange", resizeMap);
    updateAuthUi();
    refreshPublicData();
    if (state.token) {
        loadDashboard();
    }
});

function initTheme() {
    const saved = localStorage.getItem("rcm_theme");
    if (saved === "dark") {
        document.body.classList.add("dark");
    }
}

function initMap() {
    state.map = L.map("map", { zoomControl: true }).setView(MONGOLIA_CENTER, 5);
    L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
        maxZoom: 19,
        attribution: "&copy; OpenStreetMap contributors"
    }).addTo(state.map);
    state.liveLine = L.polyline([], { color: "#2563eb", weight: 5 }).addTo(state.map);
}

function bindEvents() {
    document.querySelectorAll("[data-auth-tab]").forEach(button => {
        button.addEventListener("click", () => switchAuthTab(button.dataset.authTab));
    });
    els.loginForm.addEventListener("submit", event => submitAuth(event, "login"));
    els.registerForm.addEventListener("submit", event => submitAuth(event, "register"));
    els.logoutButton.addEventListener("click", logout);
    els.startRunButton.addEventListener("click", startRun);
    els.stopRunButton.addEventListener("click", stopRun);
    els.refreshButton.addEventListener("click", () => {
        refreshPublicData();
        if (state.token) loadDashboard();
    });
    els.themeToggle.addEventListener("click", toggleTheme);
    els.searchButton.addEventListener("click", searchUsers);
    els.searchInput.addEventListener("keydown", event => {
        if (event.key === "Enter") searchUsers();
    });
}

function switchAuthTab(tab) {
    document.querySelectorAll("[data-auth-tab]").forEach(button => {
        button.classList.toggle("active", button.dataset.authTab === tab);
    });
    els.loginForm.classList.toggle("hidden", tab !== "login");
    els.registerForm.classList.toggle("hidden", tab !== "register");
    els.authStatus.textContent = "";
}

async function submitAuth(event, mode) {
    event.preventDefault();
    const form = event.currentTarget;
    const body = Object.fromEntries(new FormData(form).entries());
    try {
        const data = await request(`/auth/${mode}`, { method: "POST", body });
        state.token = data.token;
        state.user = data.user;
        localStorage.setItem("rcm_token", state.token);
        localStorage.setItem("rcm_user", JSON.stringify(state.user));
        form.reset();
        updateAuthUi();
        await loadDashboard();
        els.authStatus.textContent = "";
    } catch (error) {
        els.authStatus.textContent = error.message;
    }
}

async function logout() {
    if (state.token) {
        await request("/auth/logout", { method: "POST", auth: true }).catch(() => {});
    }
    state.token = null;
    state.user = null;
    localStorage.removeItem("rcm_token");
    localStorage.removeItem("rcm_user");
    updateAuthUi();
}

function updateAuthUi() {
    const loggedIn = Boolean(state.token && state.user);
    document.body.classList.toggle("logged-in", loggedIn);
    els.authPanel.classList.toggle("hidden", loggedIn);
    els.logoutButton.classList.toggle("hidden", !loggedIn);
    els.profilePanel.classList.toggle("hidden", !loggedIn);
    els.historyPanel.classList.toggle("hidden", !loggedIn);
    els.startRunButton.disabled = !loggedIn;
    if (loggedIn) {
        els.profileName.textContent = state.user.username;
        els.profileEmail.textContent = state.user.email;
    }
    resizeMap();
}

function resizeMap() {
    if (!state.map) return;
    setTimeout(() => state.map.invalidateSize(), 150);
}

async function startRun() {
    if (!navigator.geolocation) {
        els.gpsStatus.textContent = "GPS is not supported by this browser.";
        return;
    }
    state.points = [];
    state.distance = 0;
    state.runStart = new Date();
    state.liveLine.setLatLngs([]);
    setRunningUi(true);
    els.gpsStatus.textContent = "Waiting for GPS permission and first location...";
    state.runTimer = setInterval(updateDuration, 1000);
    state.watchId = navigator.geolocation.watchPosition(onPosition, onGpsError, {
        enableHighAccuracy: true,
        maximumAge: 1000,
        timeout: 12000
    });
}

function onPosition(position) {
    const point = {
        latitude: position.coords.latitude,
        longitude: position.coords.longitude,
        timestamp: new Date().toISOString()
    };
    const previous = state.points[state.points.length - 1];
    state.points.push(point);
    state.liveLine.addLatLng([point.latitude, point.longitude]);
    if (previous) {
        state.distance += haversine(previous, point);
    }
    const speed = position.coords.speed == null ? 0 : Math.max(0, position.coords.speed * 3.6);
    els.speedValue.textContent = speed.toFixed(1);
    els.distanceValue.textContent = (state.distance / 1000).toFixed(2);
    els.gpsStatus.textContent = `Tracking ${point.latitude.toFixed(5)}, ${point.longitude.toFixed(5)}`;
    state.map.setView([point.latitude, point.longitude], Math.max(state.map.getZoom(), 15));
}

function onGpsError(error) {
    const messages = {
        1: "GPS permission was denied. Allow location access to claim territory.",
        2: "GPS position is unavailable. Try moving outdoors.",
        3: "GPS request timed out. The run is still ready to continue."
    };
    els.gpsStatus.textContent = messages[error.code] || "GPS error while tracking.";
}

async function stopRun() {
    if (state.watchId != null) {
        navigator.geolocation.clearWatch(state.watchId);
    }
    clearInterval(state.runTimer);
    setRunningUi(false);
    if (state.points.length < 2) {
        els.gpsStatus.textContent = "Run ended, but not enough coordinates were collected.";
        return;
    }
    const duration = Math.round((Date.now() - state.runStart.getTime()) / 1000);
    try {
        const run = await request("/runs/complete", {
            method: "POST",
            auth: true,
            body: {
                startTime: state.runStart.toISOString(),
                endTime: new Date().toISOString(),
                distance: state.distance,
                duration,
                coordinates: state.points
            }
        });
        els.gpsStatus.textContent = run.areaClaimed > 0
            ? `Claim saved: ${formatArea(run.areaClaimed)}.`
            : "Run saved. Close a larger loop to claim territory.";
        await loadDashboard();
        await refreshPublicData();
    } catch (error) {
        els.gpsStatus.textContent = error.message;
    }
}

function setRunningUi(isRunning) {
    els.startRunButton.disabled = isRunning || !state.token;
    els.stopRunButton.disabled = !isRunning;
}

function updateDuration() {
    const seconds = Math.round((Date.now() - state.runStart.getTime()) / 1000);
    els.durationValue.textContent = formatDuration(seconds);
}

async function loadDashboard() {
    const profile = await request("/auth/profile", { auth: true });
    state.user = profile;
    localStorage.setItem("rcm_user", JSON.stringify(profile));
    updateAuthUi();

    const dashboard = await request("/dashboard", { auth: true });
    els.totalArea.textContent = Math.round(dashboard.totalArea).toLocaleString();
    els.totalDistance.textContent = ((dashboard.totalDistance || 0) / 1000).toFixed(2);
    els.completedRuns.textContent = dashboard.completedRuns;
    renderHistory(dashboard);
}

async function refreshPublicData() {
    const [leaderboard, territories] = await Promise.all([
        request("/leaderboard"),
        request("/territories")
    ]);
    renderLeaderboard(leaderboard);
    renderTerritories(territories);
}

function renderLeaderboard(rows) {
    els.leaderboardList.innerHTML = rows.map(row => `
        <li>
            <strong>#${row.rank}</strong>
            <span><i class="swatch" style="background:${row.color}"></i> ${escapeHtml(row.username)}</span>
            <small>${formatArea(row.totalArea)}</small>
        </li>
    `).join("") || "<li>No players yet.</li>";
}

function renderTerritories(territories) {
    state.territoryLayers.forEach(layer => layer.remove());
    state.territoryLayers = [];
    territories.forEach(territory => {
        const polygon = JSON.parse(territory.polygonCoordinates).map(p => [p.latitude, p.longitude]);
        const layer = L.polygon(polygon, {
            color: territory.color,
            fillColor: territory.color,
            fillOpacity: 0.24,
            weight: 2
        }).bindPopup(`<strong>${escapeHtml(territory.username)}</strong><br>${formatArea(territory.areaSize)}`);
        layer.addTo(state.map);
        state.territoryLayers.push(layer);
    });
}

function renderHistory(dashboard) {
    els.territoryHistory.innerHTML = dashboard.territories.map(territory => `
        <div class="history-item">
            <strong>${formatArea(territory.areaSize)}</strong><br>
            ${new Date(territory.createdAt).toLocaleString()}
        </div>
    `).join("") || "<div class='history-item'>No territory claimed yet.</div>";
}

async function searchUsers() {
    const q = els.searchInput.value.trim();
    const users = await request(`/users/search?q=${encodeURIComponent(q)}`);
    els.searchResults.innerHTML = users.map(user => `
        <div class="history-item">
            <strong><i class="swatch" style="background:${user.color}"></i> ${escapeHtml(user.username)}</strong><br>
            ${formatArea(user.totalArea)} owned
        </div>
    `).join("") || "<div class='history-item'>No users found.</div>";
}

async function request(path, options = {}) {
    const headers = { "Content-Type": "application/json" };
    if (options.auth) {
        headers.Authorization = `Bearer ${state.token}`;
    }
    const response = await fetch(`${API}${path}`, {
        method: options.method || "GET",
        headers,
        body: options.body ? JSON.stringify(options.body) : undefined
    });
    const text = await response.text();
    const data = text ? JSON.parse(text) : null;
    if (!response.ok) {
        throw new Error(data?.message || "Request failed.");
    }
    return data;
}

function toggleTheme() {
    document.body.classList.toggle("dark");
    localStorage.setItem("rcm_theme", document.body.classList.contains("dark") ? "dark" : "light");
}

function haversine(a, b) {
    const radius = 6371000;
    const dLat = toRad(b.latitude - a.latitude);
    const dLng = toRad(b.longitude - a.longitude);
    const lat1 = toRad(a.latitude);
    const lat2 = toRad(b.latitude);
    const h = Math.sin(dLat / 2) ** 2 + Math.cos(lat1) * Math.cos(lat2) * Math.sin(dLng / 2) ** 2;
    return 2 * radius * Math.atan2(Math.sqrt(h), Math.sqrt(1 - h));
}

function toRad(value) {
    return value * Math.PI / 180;
}

function formatDuration(seconds) {
    const minutes = Math.floor(seconds / 60);
    const rest = seconds % 60;
    return `${String(minutes).padStart(2, "0")}:${String(rest).padStart(2, "0")}`;
}

function formatArea(area) {
    if (!area) return "0 m²";
    if (area >= 1_000_000) return `${(area / 1_000_000).toFixed(2)} km²`;
    return `${Math.round(area).toLocaleString()} m²`;
}

function escapeHtml(value) {
    return String(value).replace(/[&<>"']/g, char => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        "\"": "&quot;",
        "'": "&#039;"
    }[char]));
}
