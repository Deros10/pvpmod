import json
import os
import shutil
import threading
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
        self.geometry("540x310")
        self.resizable(False, False)
        self.configure(bg="#07132B")

        self.mods_dir = default_mods_dir()
        self.status_var = tk.StringVar(value="Gotowy do pracy")
        self.busy = False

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

        self.dl_btn = tk.Button(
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
            command=self.start_download,
        )
        self.dl_btn.pack(pady=(24, 10))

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
            wraplength=500,
        ).pack(side="bottom", pady=18)

    def open_mods_dir(self):
        self.mods_dir.mkdir(parents=True, exist_ok=True)
        os.startfile(self.mods_dir)

    def start_download(self):
        if self.busy:
            return
        self.busy = True
        self.dl_btn.configure(state="disabled")
        self.status_var.set("Sprawdzanie GitHub Releases...")
        threading.Thread(target=self._download_worker, daemon=True).start()

    def _set_status(self, text: str):
        self.after(0, lambda: self.status_var.set(text))

    def _finish_download(self, text: str):
        def _apply():
            self.status_var.set(text)
            self.busy = False
            self.dl_btn.configure(state="normal")

        self.after(0, _apply)

    def _download_worker(self):
        try:
            api_url = f"https://api.github.com/repos/{GITHUB_REPO}/releases/latest"
            req = urllib.request.Request(api_url, headers={"User-Agent": APP_TITLE})
            with urllib.request.urlopen(req, timeout=15) as resp:
                data = json.loads(resp.read().decode("utf-8"))

            assets = data.get("assets", [])
            jar_asset = next((a for a in assets if a.get("name", "").endswith(".jar")), None)
            if not jar_asset:
                self._finish_download("Brak pliku .jar w najnowszym Release.")
                return

            self.mods_dir.mkdir(parents=True, exist_ok=True)
            target = self.mods_dir / MOD_FILENAME
            tmp_target = self.mods_dir / (MOD_FILENAME + ".tmp")

            dl_req = urllib.request.Request(
                jar_asset["browser_download_url"],
                headers={"User-Agent": APP_TITLE},
            )
            with urllib.request.urlopen(dl_req, timeout=30) as dl:
                tmp_target.write_bytes(dl.read())

            shutil.move(str(tmp_target), str(target))
            self._finish_download(f"Zaktualizowano: {data.get('tag_name', 'latest')}")
        except Exception as exc:
            self._finish_download(f"Błąd: {exc}")


if __name__ == "__main__":
    FaronLauncher().mainloop()
