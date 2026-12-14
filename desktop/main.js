const { app, BrowserWindow, ipcMain, shell } = require('electron');
const path = require('path');
const fs = require('fs');

if (!app.requestSingleInstanceLock()) { app.quit(); }
let win;
function create() {
  win = new BrowserWindow({
    width: 1100, height: 860, minWidth: 420, minHeight: 600,
    title: 'Extensya Invoice Social Committee', icon: path.join(__dirname, 'icon.png'),
    autoHideMenuBar: true, backgroundColor: '#0b6b3a',
    webPreferences: { preload: path.join(__dirname, 'preload.js'), contextIsolation: true, sandbox: false }
  });
  win.loadFile(path.join(__dirname, 'app', 'index.html'));
  win.webContents.setWindowOpenHandler(({ url }) => { if (/^https?:/.test(url)) shell.openExternal(url); return { action: 'deny' }; });
  win.webContents.on('will-navigate', (e, url) => { if (!url.startsWith('file:')) { e.preventDefault(); shell.openExternal(url); } });
}
app.on('second-instance', () => { if (win) { if (win.isMinimized()) win.restore(); win.focus(); } });
app.whenReady().then(create);
app.on('window-all-closed', () => app.quit());

const outDir = () => { const d = path.join(app.getPath('downloads'), 'فواتير اللجنة'); fs.mkdirSync(d, { recursive: true }); return d; };
ipcMain.on('save-file', (e, name, b64) => {
  try {
    const safe = name.replace(/[\\/:*?"<>|]/g, '-');
    let p = path.join(outDir(), safe);
    if (fs.existsSync(p)) { const ext = path.extname(safe), base = safe.slice(0, -ext.length || undefined); p = path.join(outDir(), base + ' ' + Date.now() + ext); }
    fs.writeFileSync(p, Buffer.from(b64, 'base64'));
    e.returnValue = 'ok:' + p;
  } catch (err) { e.returnValue = 'err:' + err.message; }
});
ipcMain.on('open-file', (e, p) => { shell.openPath(p); });
ipcMain.on('show-file', (e, p) => { shell.showItemInFolder(p); });
