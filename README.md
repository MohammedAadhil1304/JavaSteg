# 🔐 Image Steganography App

A Java Swing desktop application that hides secret text messages inside PNG images using **LSB (Least Significant Bit) steganography** — with zero visible change to the image.

---

## ✨ Features

- 🔒 **Encode** — Embed a secret text message into any image
- 🔓 **Decode** — Extract a hidden message from a stego-image
- 🖼️ Supports standard image formats (PNG recommended for lossless output)
- 🎨 Dark-themed GUI built with Java Swing
- ⚡ No external libraries required — pure Java SE

---

## 🖥️ Screenshots

> _Run the app to see the dark-themed GUI with Encode and Decode buttons._

---

## 🛠️ How It Works

The app uses **LSB (Least Significant Bit)** encoding on the **blue channel** of each pixel:

1. Each character of the message is converted to its 8-bit binary representation.
2. Each bit is embedded into the **least significant bit** of the blue component of consecutive pixels.
3. A **null terminator (`\0`)** marks the end of the hidden message.
4. The resulting image looks visually identical to the original.

> ⚠️ Always save the encoded image as **PNG** to avoid lossy compression destroying the hidden data.

---

## 📋 Requirements

| Requirement | Version |
|-------------|---------|
| Java JDK    | 8 or higher |
| OS          | Windows / macOS / Linux |

---

## 🚀 Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/your-username/javasteg.git
cd javasteg
```

### 2. Compile

```bash
javac SteganographyApp.java
```

### 3. Run

```bash
java SteganographyApp
```

---

## 📖 Usage

### Encoding a Message

1. Click **🔒 Encode Message**
2. Select a source image (PNG/JPG)
3. Type your secret message in the dialog
4. Choose a save location — **save as `.png`** to preserve the hidden data

### Decoding a Message

1. Click **🔓 Decode Message**
2. Select the previously encoded PNG image
3. The hidden message will be displayed in a popup dialog

---

## 📁 Project Structure

```
javasteg/
├── SteganographyApp.java   # Main application source (GUI + steganography logic)
├── SteganographyApp.class  # Compiled bytecode
├── Main.class              # Compiled entry point
└── README.md               # Project documentation
```

---

## ⚙️ Key Methods

| Method | Description |
|--------|-------------|
| `embedText(BufferedImage, String)` | Encodes a message into an image using LSB on the blue channel |
| `extractText(BufferedImage)` | Decodes and returns the hidden message from an image |
| `main(String[])` | Launches the Swing GUI |

---

## ⚠️ Limitations

- The image must be large enough to hold the message (1 pixel per bit → 8 pixels per character)
- Only **plain text** messages are supported
- Output must be saved as **PNG** — JPEG compression will corrupt the hidden data
- No encryption is applied; the message is hidden but not secured

---

## 📄 License

This project is open source and available under the [MIT License](LICENSE).

---

## 🙋 Author

Made with ☕ and Java.
