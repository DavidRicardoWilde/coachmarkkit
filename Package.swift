// swift-tools-version: 5.10
import PackageDescription

/// Coach marks and feature tours for SwiftUI.
let package = Package(
    name: "CoachMarkKit",
    defaultLocalization: "en",
    platforms: [
        .iOS(.v17)
    ],
    products: [
        .library(name: "CoachMarkKit", targets: ["CoachMarkKit"])
    ],
    targets: [
        .target(name: "CoachMarkKit", resources: [.process("Resources")]),
        .testTarget(name: "CoachMarkKitTests", dependencies: ["CoachMarkKit"])
    ]
)
