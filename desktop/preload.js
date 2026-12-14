const { contextBridge, ipcRenderer } = require('electron');
contextBridge.exposeInMainWorld('DesktopBridge', {
  saveFile: (name, b64, mime) => ipcRenderer.sendSync('save-file', name, b64),
  open: (p) => ipcRenderer.send('open-file', p),
  print: (p) => ipcRenderer.send('open-file', p),
  share: (p) => ipcRenderer.send('show-file', p)
});
