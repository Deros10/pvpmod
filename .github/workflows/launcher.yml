import json
import os
import shutil
import tkinter as tk
import urllib.request
from pathlib import Path

APP_TITLE = "FaronBoost Launcher"
GITHUB_REPO = "Deros10/pvpmod"
MOD_FILENAME = "FaronBoost-1.0.0.jar"


def default_mods_dir() -> Path:
    appdata = os.environ.get("APPDATA")
    if appdata:
        return Path(appdata) / ".minecraft" / "mods"
    return Path.home() / ".minecraft" / "mods"


class FaronLauncher(tk.Tk):
    def __init__(self):
        super().__init__()
        self.title(APP_TITLE)
        self.geometry("520x300")
        self.resizable(False, False)
        self.configure(bg="#07132B")

        self.mods_dir = default_mods_dir()
        self.status_var = tk.StringVar(value="Gotowy do pracy")

        tk.Label(
            self,
            text="FARON BOOST",
            font=("Segoe UI", 22, "bold"),
            fg="#60A5FA",
            bg="#07132B",
        ).pack(pady=(28, 4))

        tk.Label(
            self,
            text=f"Folder mods: {self.mods_dir}",
            font=("Segoe UI", 9),
            fg="#93C5FD",
            bg="#07132B",
        ).pack()

        tk.Button(
            self,
            text="Pobierz najnowszy mod z GitHub Releases",
            font=("Segoe UI", 11, "bold"),
            fg="#FFFFFF",
            bg="#2563EB",
            activebackground="#1D4ED8",
            activeforeground="#FFFFFF",
            relief="flat",
            padx=18,
            pady=10,
            command=self.download_latest_release,
        ).pack(pady=(24, 10))

        tk.Button(
            self,
            text="Otwórz folder mods",
            font=("Segoe UI", 10),
            fg="#DBEAFE",
            bg="#0F234A",
            activebackground="#17356E",
            activeforeground="#FFFFFF",
            relief="flat",
            padx=14,
            pady=6,
            command=self.open_mods_dir,
        ).pack()

        tk.Label(
            self,
            textvariable=self.status_var,
            font=("Segoe UI", 10),
            fg="#E2E8F0",
            bg="#07132B",
        ).pack(side="bottom", pady=18)

    def open_mods_dir(self):
        self.mods_dir.mkdir(parents=True, exist_ok=True)
        os.startfile(self.mods_dir)

    def download_latest_release(self):
        self.status_var.set("Sprawdzanie GitHub Releases...")
        self.update_idletasks()
        try:
            api_url = f"https://api.github.com/repos/{GITHUB_REPO}/releases/latest"
            req = urllib.request.Request(api_url, headers={"User-Agent": APP_TITLE})
            with urllib.request.urlopen(req, timeout=15) as resp:
                data = json.loads(resp.read().decode("utf-8"))

            assets = data.get("assets", [])
            jar_asset = next((a for a in assets if a.get("name", "").endswith(".jar")), None)
            if not jar_asset:
                self.status_var.set("Brak pliku .jar w najnowszym Release.")
                return

            self.mods_dir.mkdir(parents=True, exist_ok=True)
            target = self.mods_dir / MOD_FILENAME
            tmp_target = self.mods_dir / (MOD_FILENAME + ".tmp")

            with urllib.request.urlopen(jar_asset["browser_download_url"], timeout=30) as dl:
                tmp_target.write_bytes(dl.read())

            shutil.move(str(tmp_target), str(target))
            self.status_var.set(f"Zaktualizowano: {data.get('tag_name', 'latest')}")
        except Exception as exc:
            self.status_var.set(f"Błąd: {exc}")


if __name__ == "__main__":
    FaronLauncher().mainloop()
