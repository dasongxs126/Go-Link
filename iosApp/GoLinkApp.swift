import SwiftUI
import GoLinkShared

@main
struct GoLinkApp: App {
    var body: some Scene {
        WindowGroup {
            ComposeRoot().ignoresSafeArea()
        }
    }
}

private struct ComposeRoot: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(_ controller: UIViewController, context: Context) {}
}
