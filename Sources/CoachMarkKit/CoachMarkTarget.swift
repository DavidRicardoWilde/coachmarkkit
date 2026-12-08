import SwiftUI
import UIKit

extension View {
    /// Marks this control as the one a step with the same `id` points at.
    ///
    /// Measured with UIKit, not SwiftUI's `.global` space: inside a toolbar
    /// or a sheet, `.global` is the host's space rather than the screen's.
    ///
    /// In a navigation bar or toolbar, put it on the item's control itself
    /// (the Button or Menu), never inside its label, and give the control an
    /// icon-only label. SwiftUI turns a toolbar Menu with a `Label` into a
    /// UIKit bar button and never puts the tagged view on screen.
    ///
    /// The same id given as an `accessibilityIdentifier` is a fallback: the
    /// tour also searches every window for it, which helps with views SwiftUI
    /// hands to UIKit.
    public func coachMarkTarget(_ id: String) -> some View {
        background { CoachMarkTargetView(id: id).allowsHitTesting(false).accessibilityHidden(true) }
    }
}

private struct CoachMarkTargetView: UIViewRepresentable {
    let id: String

    func makeUIView(context: Context) -> UIView {
        let view = UIView()
        view.isUserInteractionEnabled = false
        view.backgroundColor = .clear
        CoachMarkTargets.shared.register(view, id: id)
        return view
    }

    func updateUIView(_ view: UIView, context: Context) {
        CoachMarkTargets.shared.register(view, id: id)
    }

    static func dismantleUIView(_ view: UIView, coordinator: ()) {
        CoachMarkTargets.shared.unregister(view)
    }
}

/// Every tagged control by id, held weakly.
@MainActor
final class CoachMarkTargets {
    static let shared = CoachMarkTargets()

    private final class Entry {
        weak var view: UIView?
        init(_ view: UIView) { self.view = view }
    }

    private var entries: [String: [Entry]] = [:]

    func register(_ view: UIView, id: String) {
        unregister(view)
        entries[id, default: []].append(Entry(view))
    }

    func unregister(_ view: UIView) {
        for key in entries.keys {
            entries[key]?.removeAll { $0.view == nil || $0.view === view }
        }
    }

    /// The tagged control's frame in `window`, or nil while it can't be seen
    /// on screen. When several views share an id, the first one on screen wins.
    func frame(of id: String, in window: UIWindow, searching windows: [UIWindow]) -> CGRect? {
        for entry in entries[id] ?? [] {
            guard let view = entry.view, let frame = Self.screenFrame(of: view, in: window) else { continue }
            if Self.isOnScreen(frame, in: window) { return frame }
        }
        for host in windows where host !== window && !host.isHidden {
            if let match = Self.search(host, for: id), let frame = Self.screenFrame(of: match, in: window),
               Self.isOnScreen(frame, in: window) {
                return frame
            }
        }
        return nil
    }

    private static func isOnScreen(_ frame: CGRect, in window: UIWindow) -> Bool {
        window.bounds.contains(CGPoint(x: frame.midX, y: frame.midY))
    }

    private static func screenFrame(of object: NSObject, in window: UIWindow) -> CGRect? {
        if let view = object as? UIView {
            guard view.window != nil, !view.isHidden, view.alpha > 0, !view.bounds.isEmpty,
                  !isHiddenByAncestor(view) else { return nil }
            return view.convert(view.bounds, to: window as UICoordinateSpace)
        }
        // An accessibility element's frame is in screen coordinates.
        let frame = object.accessibilityFrame
        guard !frame.isEmpty, let screen = window.windowScene?.screen else { return nil }
        return window.convert(frame, from: screen.coordinateSpace)
    }

    private static func isHiddenByAncestor(_ view: UIView) -> Bool {
        var current = view.superview
        while let ancestor = current {
            if ancestor.isHidden || ancestor.alpha == 0 { return true }
            current = ancestor.superview
        }
        return false
    }

    private static func search(_ view: UIView, for identifier: String) -> NSObject? {
        if view.isHidden || view.alpha == 0 { return nil }
        if view.accessibilityIdentifier == identifier, !view.bounds.isEmpty { return view }
        for subview in view.subviews {
            if let match = search(subview, for: identifier) { return match }
        }
        for case let element as NSObject in view.accessibilityElements ?? []
        where (element as? UIAccessibilityIdentification)?.accessibilityIdentifier == identifier {
            return element
        }
        return nil
    }
}
