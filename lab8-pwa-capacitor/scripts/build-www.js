/**
 * Скрипт сборки статических веб-ресурсов PWA в каталог www/ для Capacitor.
 */
const fs = require('fs');
const path = require('path');

const root = path.resolve(__dirname, '..');
const outDir = path.join(root, 'www');

function copyRecursive(src, dest) {
    if (!fs.existsSync(src)) return;
    const stat = fs.statSync(src);
    if (stat.isDirectory()) {
        fs.mkdirSync(dest, { recursive: true });
        for (const entry of fs.readdirSync(src)) {
            copyRecursive(path.join(src, entry), path.join(dest, entry));
        }
    } else {
        fs.mkdirSync(path.dirname(dest), { recursive: true });
        fs.copyFileSync(src, dest);
    }
}

fs.rmSync(outDir, { recursive: true, force: true });
fs.mkdirSync(outDir, { recursive: true });

['index.html', 'manifest.json', 'sw.js', 'css', 'js', 'icons'].forEach((item) => {
    copyRecursive(path.join(root, item), path.join(outDir, item));
});

console.log('PWA web assets copied to www/ successfully.');
