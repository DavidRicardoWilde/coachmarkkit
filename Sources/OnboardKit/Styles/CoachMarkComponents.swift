import SwiftUI

/// The parts the built-in styles share: the dim with its hole, the ring, the
/// arrow, step dots, the primary button with its dwell countdown, and the
/// auto-dismiss bar.

/// Fills the screen with `color`, leaving a hole over the spotlight. A tap on it runs `onTap`.
struct CoachMarkDim: View {
    let color: Color
    let spot: CGRect
    let cornerRadius: CGFloat
    var feather: CGFloat = 0
    let onTap: () -> Void

    var body: some View {
        color
            .mask {
                Rectangle()
                    .overlay(alignment: .topLeading) {
                        RoundedRectangle(cornerRadius: cornerRadius, style: .continuous)
                            .frame(width: spot.width, height: spot.height)
                            .offset(x: spot.minX, y: spot.minY)
                            .blur(radius: feather)
                            .blendMode(.destinationOut)
                    }
                    .compositingGroup()
            }
            .contentShape(Rectangle())
            .onTapGesture(perform: onTap)
            .accessibilityHidden(true)
    }
}

/// The ring of light just outside the spotlight.
struct CoachMarkRing: View {
    let spot: CGRect
    let cornerRadius: CGFloat
    let color: Color
    let width: CGFloat

    var body: some View {
        RoundedRectangle(cornerRadius: cornerRadius + width, style: .continuous)
            .strokeBorder(color, lineWidth: width)
            .frame(width: spot.width + width * 2, height: spot.height + width * 2)
            .offset(x: spot.minX - width, y: spot.minY - width)
            .allowsHitTesting(false)
            .accessibilityHidden(true)
    }
}

/// The small triangle that joins a card to its target.
struct CoachMarkArrow: Shape {
    let pointsUp: Bool

    func path(in rect: CGRect) -> Path {
        Path { path in
            let tip = pointsUp ? rect.minY : rect.maxY
            let base = pointsUp ? rect.maxY : rect.minY
            path.move(to: CGPoint(x: rect.midX, y: tip))
            path.addLine(to: CGPoint(x: rect.maxX, y: base))
            path.addLine(to: CGPoint(x: rect.minX, y: base))
            path.closeSubpath()
        }
    }
}

extension View {
    /// Places an arrow of `size` on the card's edge at `layout.arrowBase`.
    func coachMarkArrow(_ layout: CoachMarkLayout, size: CGSize, color: Color) -> some View {
        CoachMarkArrow(pointsUp: layout.edge == .below)
            .fill(color)
            .frame(width: size.width, height: size.height + 1)
            .position(x: layout.arrowBase.x,
                      y: layout.edge == .below ? layout.arrowBase.y - size.height / 2 + 0.5
                                               : layout.arrowBase.y + size.height / 2 - 0.5)
            .accessibilityHidden(true)
    }
}

/// Progress dots: the current step is a wider pill in the accent.
struct CoachMarkStepDots: View {
    let configuration: CoachMarkStyleConfiguration
    var inactive: Color = Color.primary.opacity(0.2)

    var body: some View {
        HStack(spacing: 5) {
            ForEach(0..<configuration.count, id: \.self) { index in
                Capsule()
                    .fill(index == configuration.index ? configuration.accent : inactive)
                    .frame(width: index == configuration.index ? 18 : 6, height: 6)
            }
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(configuration.positionText)
    }
}

/// Segmented progress: one bar per step, filled up to the current one.
struct CoachMarkSegments: View {
    let configuration: CoachMarkStyleConfiguration

    var body: some View {
        HStack(spacing: 5) {
            ForEach(0..<configuration.count, id: \.self) { index in
                Capsule()
                    .fill(index <= configuration.index ? configuration.accent : Color.primary.opacity(0.14))
                    .frame(height: 4)
            }
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(configuration.positionText)
    }
}

/// The button that moves the tour on. While the minimum dwell runs it is
/// disabled, says "Next in 3", and fills from the leading edge.
struct CoachMarkPrimaryButton: View {
    let configuration: CoachMarkStyleConfiguration
    let fill: Color
    let label: Color
    var height: CGFloat = 50
    var expands = true
    /// The label's colour while the dwell counts down, on a pale track.
    var waitingLabel: Color = .primary
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    var body: some View {
        Button(action: configuration.next) {
            title
                .font(.body.weight(.semibold))
                .lineLimit(1)
                .minimumScaleFactor(0.8)
                .monospacedDigit()
                .foregroundStyle(configuration.canAdvance ? label : waitingLabel)
                .padding(.horizontal, 20)
                .frame(maxWidth: expands ? .infinity : nil, minHeight: height)
                .background {
                    if configuration.canAdvance {
                        Capsule().fill(fill)
                    } else {
                        // While waiting: a pale track that fills from the leading edge.
                        Capsule().fill(waitingLabel.opacity(0.08))
                            .overlay(alignment: .leading) {
                                GeometryReader { proxy in
                                    Rectangle()
                                        .fill(fill.opacity(0.28))
                                        .frame(width: proxy.size.width * configuration.dwellProgress)
                                }
                            }
                            .clipShape(Capsule())
                    }
                }
                .contentShape(Capsule())
                .animation(reduceMotion ? nil : .easeOut(duration: 0.2), value: configuration.canAdvance)
        }
        .buttonStyle(.plain)
        .disabled(!configuration.canAdvance)
        .accessibilityIdentifier("coachMark.next")
        .sensoryFeedback(.impact(weight: .light), trigger: configuration.canAdvance) { old, new in !old && new }
    }

    private var title: Text {
        configuration.canAdvance
            ? configuration.closingTitle
            : Text("coachMark.nextIn \(configuration.dwellRemaining)", bundle: .module)
    }
}

/// A plain text button: Back, Skip, Not now.
struct CoachMarkTextButton: View {
    let title: Text
    var color: Color = .secondary
    var identifier: String
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            title
                .font(.subheadline.weight(.semibold))
                .foregroundStyle(color)
                .padding(.horizontal, 8)
                .frame(minHeight: 44)
                .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityIdentifier(identifier)
    }
}

/// The step's own action, as a secondary button beside the primary one.
struct CoachMarkActionButton: View {
    let action: CoachMarkAction
    let configuration: CoachMarkStyleConfiguration
    let fill: Color
    let label: Color

    var body: some View {
        Button(action: configuration.runAction) {
            action.title
                .font(.body.weight(.semibold))
                .lineLimit(1)
                .minimumScaleFactor(0.8)
                .foregroundStyle(label)
                .padding(.horizontal, 16)
                .frame(maxWidth: .infinity, minHeight: 50)
                .background(Capsule().fill(fill))
                .contentShape(Capsule())
        }
        .buttonStyle(.plain)
        .accessibilityIdentifier("coachMark.action")
    }
}

/// The time left before auto-dismiss, as a bar that drains from the trailing edge.
struct CoachMarkAutoDismissBar: View {
    let progress: Double
    let color: Color

    var body: some View {
        GeometryReader { proxy in
            Rectangle()
                .fill(color)
                .frame(width: proxy.size.width * progress)
        }
        .frame(height: 3)
        .accessibilityHidden(true)
    }
}

extension View {
    /// Adds the auto-dismiss bar along the bottom edge when the configuration has one to show.
    /// Pass `drawsRing` when the style draws `.ring` itself, so the bar is left out.
    @ViewBuilder
    func coachMarkAutoDismissBar(_ configuration: CoachMarkStyleConfiguration, color: Color,
                                 drawsRing: Bool = false) -> some View {
        let indicator = configuration.autoDismissIndicator
        if let progress = configuration.autoDismissProgress, indicator != .hidden, !(drawsRing && indicator == .ring) {
            overlay(alignment: .bottomLeading) { CoachMarkAutoDismissBar(progress: progress, color: color) }
        } else {
            self
        }
    }

    /// Reports this view's frame in the overlay as the part that takes touches.
    func coachMarkInteractiveFrame(_ configuration: CoachMarkStyleConfiguration) -> some View {
        onGeometryChange(for: CGRect.self) { $0.frame(in: .global) } action: { configuration.setInteractiveFrame($0) }
    }
}
