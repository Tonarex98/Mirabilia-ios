import SwiftUI
import ComposeApp

@main
struct MirabiliaApp: App {
    var body: some Scene {
        WindowGroup { ComposeView().ignoresSafeArea() }
    }
}

struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController { AppKt.MainViewController() }
    func updateUIViewController(_ controller: UIViewController, context: Context) {}
}
