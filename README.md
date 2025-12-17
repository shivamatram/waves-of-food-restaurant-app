# 🍽️ Waves Of Food

A modern Android food delivery application built with Kotlin, featuring real-time order tracking, Firebase integration, and a beautiful Material Design UI.

## 📱 Features

- **User Authentication** - Secure login and signup with Firebase Authentication
- **Real-time Order Tracking** - Track your food delivery in real-time
- **Menu Browsing** - Browse restaurants and food items with detailed information
- **Shopping Cart** - Add items to cart and manage your orders
- **Payment Integration** - Seamless payment processing
- **Order History** - View past orders and reorder favorites
- **User Profile** - Manage personal information and preferences
- **Push Notifications** - Stay updated on order status

## 🛠️ Tech Stack

- **Language**: Kotlin
- **Build System**: Gradle (Kotlin DSL)
- **Backend**: Firebase
  - Authentication
  - Firestore Database
  - Cloud Messaging
  - Cloud Storage
- **UI**: Material Design Components
- **Architecture**: MVVM (Model-View-ViewModel)

## 📋 Prerequisites

- Android Studio Arctic Fox or later
- JDK 11 or higher
- Android SDK 24 or higher
- Firebase account and project setup

## 🚀 Getting Started

1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/WavesOfFood.git
   cd WavesOfFood
   ```

2. **Open in Android Studio**
   - Open Android Studio
   - Select "Open an existing project"
   - Navigate to the cloned directory

3. **Configure Firebase**
   - Create a Firebase project at [Firebase Console](https://console.firebase.google.com/)
   - Download `google-services.json`
   - Place it in the `app/` directory

4. **Build and Run**
   ```bash
   ./gradlew assembleDebug
   ```
   Or use Android Studio's Run button (Shift+F10)

## 📂 Project Structure

```
WavesOfFood/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/          # Kotlin source files
│   │   │   ├── res/           # Resources (layouts, drawables, etc.)
│   │   │   └── AndroidManifest.xml
│   │   ├── androidTest/       # Instrumented tests
│   │   └── test/              # Unit tests
│   ├── build.gradle.kts       # App-level build configuration
│   └── google-services.json   # Firebase configuration
├── gradle/                    # Gradle wrapper files
├── build.gradle.kts           # Project-level build configuration
└── settings.gradle.kts        # Gradle settings
```

## 🔧 Configuration

### Local Properties
Create a `local.properties` file in the root directory:
```properties
sdk.dir=/path/to/your/Android/sdk
```

### Firebase Setup
Ensure your `google-services.json` is properly configured with:
- Authentication providers enabled
- Firestore database created
- Cloud Messaging configured

## 🧪 Testing

Run unit tests:
```bash
./gradlew test
```

Run instrumented tests:
```bash
./gradlew connectedAndroidTest
```

## 📦 Building

### Debug Build
```bash
./gradlew assembleDebug
```

### Release Build
```bash
./gradlew assembleRelease
```

## 🎨 Design

The app follows Material Design guidelines with a custom color scheme featuring vibrant oranges and reds, creating an appetizing and modern user interface.

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

1. Fork the project
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 👤 Author

**Your Name**
- GitHub: [@yourusername](https://github.com/yourusername)

## 🙏 Acknowledgments

- Firebase for backend services
- Material Design for UI components
- Android community for resources and support

## 📞 Support

For support, email support@wavesoffood.com or create an issue in this repository.

---

Made with ❤️ for food lovers everywhere
