// swift-tools-version: 5.10
import PackageDescription

/// Coach marks, feature tours and the rest of onboarding for SwiftUI.
let package = Package(
    name: "OnboardKit",
    defaultLocalization: "en",
    platforms: [
        .iOS(.v17)
    ],
    products: [
        .library(name: "OnboardKit", targets: ["OnboardKit"])
    ],
    targets: [
        .target(name: "OnboardKit", resources: [.process("Resources")]),
        .testTarget(name: "OnboardKitTests", dependencies: ["OnboardKit"])
    ]
)
