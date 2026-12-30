package app;

public class App {

    public static void main(String[] args) {

        if (args.length == 0) {
            AppWithoutFile manualApp = new AppWithoutFile();
            manualApp.start();
        } else {
            AppWithFile fileApp = new AppWithFile();
            fileApp.start(args[0]);
        }
    }
}