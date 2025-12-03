# Simple Locale Dump
極簡的 Android 日期與數字格式檢視器

### 爲什麼要做這個東西
在檢測軟體時發現部分軟體使用的日期格式（d/M/yyyy）與我選用的語言習慣（yyyy/M/d）不同，爲了釐清是潛在的「語言 fallback」歷史遺留問題或者其他問題，我嘗試尋求 ICU (International Components for Unicode) Test Apps 的幫助，無奈最新版已經不支援 apk 了；後來我又找上了 `adb shell` 試圖取得 ICU 層的原始 locale 定義，或者執行 Java runtime 取得更多資訊，可惜這條路也被 Android 16 跟 Samsung 聯合封死。

最終萬般無奈之下，只能做成 apk 安裝起來看了。

### 編譯與封裝
雖然 repo 裡就附有 apk 檔案（跟編譯流程相比僅僅差在檔名的不同）。  
但如果你有疑慮的話，可以照下面流程自行打包一次。  
爲了盡可能減低負擔，以下流程使用 CLI version SDK。  

0. 我的環境是 **Zorin OS 17** （基於 **Ubuntu 22.04**）

1. 安裝 OpenJDK 17 或更新版本
```sh
sudo apt install openjdk-17-jdk
```

2. 下載 command line tools  
用瀏覽器開[這個頁面](https://developer.android.com/studio)，往下捲到「Command line tools only」（僅限指令列工具）那一段：  
下載 Linux 版 zip，檔名類似：
```
commandlinetools-linux-xxxx_latest.zip
```
假設你把它放在 `~/Downloads`  
然後解壓並放到固定路徑：
```sh
mkdir -p ~/Android/cmdline-tools
cd ~/Android/cmdline-tools
unzip ~/Downloads/commandlinetools-linux-*_latest.zip -d tmp
mv tmp/cmdline-tools latest
rm -rf tmp
```

3. 設定環境變數  
在你的 shell 設定檔加上，例如 `~/.bashrc`：
```sh
export ANDROID_SDK_ROOT="$HOME/Android"
export PATH="$ANDROID_SDK_ROOT/cmdline-tools/latest/bin:$ANDROID_SDK_ROOT/platform-tools:$PATH"
```
然後執行指令重新載入，或直接重開終端機：
```sh
source ~/.bashrc
```

4. 用 sdkmanager 安裝必要套件  
先執行：
```sh
sdkmanager --list
```
然後裝三個套件：
```sh
sdkmanager "platform-tools" "platforms;android-34" "build-tools;34.0.0"
```

5. 複製這個專案
```sh
git clone https://github.com/LianSheng197/Simple-Locale-Dump
```

6. 一鍵編譯
```sh
./build.sh
```
執行成功後應該會看到目錄底下出現一個 `locale_dump.apk` 了。

### 畫面截圖
![](./screenshot.jpg)