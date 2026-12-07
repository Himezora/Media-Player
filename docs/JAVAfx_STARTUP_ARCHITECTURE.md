
# JAVAFX_STARTUP_ARCHITECTURE

## 1. Application Architecture

The JavaFX application is structured around centralized view management and root-based navigation.

### Main Components

| Class | Responsibility |
|---|---|
| `Main` | Extends `Application`, manages startup and Stage configuration. |
| `ViewManager` | Initializes, stores, preloads and switches between views. |
| `MainMenuView` | Main menu of the application. |
| `AccountView` | Account-related interface. |
| `PlaylistView` | Displays playlists. |
| `PlaylistDetailView` | Displays details of a selected playlist. |
| `SettingsView` | Application settings. |

All views are initialized once and stored in `ViewManager`.

Navigation happens by replacing the current Scene root:

```java
scene.setRoot(view.getRoot());
```

This allows views to be reused without recreating their entire UI structure.

---

## 2. JavaFX Threading Model

### JavaFX Application Thread

The JavaFX Application Thread is responsible for executing UI-related operations.

Examples:
- Modifying UI components.
- Changing the Scene root.
- Processing event handlers.
- Updating controls and layouts.
- Executing `AnimationTimer.handle()`.

UI modifications should generally happen on this thread.

### Event Queue

JavaFX processes scheduled tasks through its event queue.

`Platform.runLater()` schedules a Runnable for execution on the JavaFX Application Thread.

```java
Platform.runLater(() -> {
    scene.setRoot(mainMenuView.getRoot());
});
```

Important:
- The Runnable executes later, not immediately.
- It executes on the JavaFX Application Thread.
- It does not guarantee that a separate rendering pulse happens before execution.
- It should not be used as a rendering synchronization mechanism.

### Rendering Pulse

JavaFX periodically processes rendering pulses.

A pulse can involve several operations:

1. Processing CSS updates.
2. Performing layout calculations.
3. Processing animations.
4. Preparing rendering updates.
5. Rendering the updated scene.

A pulse is not the same thing as an event queue execution.

UI code can execute on the JavaFX Application Thread outside pulse processing.

---

## 3. AnimationTimer

`AnimationTimer` provides a callback that is executed during JavaFX animation pulses.

```java
new AnimationTimer() {
    @Override
    public void handle(long now) {
        // Executes during a JavaFX pulse.
    }
}.start();
```

Important characteristics:

- `handle()` executes on the JavaFX Application Thread.
- It is called once per active animation pulse.
- It is useful for synchronizing operations with the pulse lifecycle.
- It does not mean that rendering has already completed.
- Calling `stop()` inside `handle()` prevents further callbacks.

### AnimationTimer vs. Platform.runLater()

| Feature | AnimationTimer | Platform.runLater() |
|---|---|---|
| Execution thread | JavaFX Thread | JavaFX Thread |
| Execution timing | Animation pulse | Event queue |
| Repeated execution | Every active pulse | Once per scheduled task |
| Rendering synchronization | Executes during pulse processing | No pulse guarantee |
| Typical use | Pulse-based operations | Deferred UI operations |

---

## 4. Stage and Scene Initialization

The application startup begins in `Main.start()`.

```java
@Override
public void start(Stage stage) throws Exception {
    Client.getClient().init();

    stage.setTitle(Client.getClient().getClientName());

    double screenWidth =
            Screen.getPrimary().getVisualBounds().getWidth();

    double screenHeight =
            Screen.getPrimary().getVisualBounds().getHeight();

    stage.setWidth(screenWidth * 0.52);
    stage.setHeight(screenHeight * 0.6);

    Scene scene = new Scene(new Pane());

    stage.setFullScreenExitHint("");
    stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);

    scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
        if (event.getCode() == KeyCode.F11) {
            stage.setFullScreen(!stage.isFullScreen());
            event.consume();
        }
    });

    stage.setScene(scene);
    stage.show();

    // Deferred initialization follows.
}
```

### Important: stage.show()

`stage.show()` requests that the Stage becomes visible.

It does not synchronously guarantee that:
- The first frame has been rendered.
- All CSS calculations are complete.
- All layouts have been calculated.
- The window is already fully visible on the screen.

JavaFX processes the actual UI updates through its pulse mechanism.

---

## 5. ViewManager

The `ViewManager` centralizes view initialization and navigation.

### Initialization

```java
public ViewManager(Scene scene) {
    this.scene = scene;
    initViews();
}

private void initViews() {
    mainMenuView = new MainMenuView(this);
    accountView = new AccountView(this);
    playlistView = new PlaylistView(this);
    playlistDetailView = new PlaylistDetailView(this);
    settingsView = new SettingsView(this);
}
```

Each view is created once and stored as a field.

### Navigation

```java
private void setRoot(Parent root) {
    scene.setRoot(root);
}

public void showMainMenuView() {
    setRoot(mainMenuView.getRoot());
}

public void showAccountView() {
    setRoot(accountView.getRoot());
}

public void showPlaylistView() {
    setRoot(playlistView.getRoot());
}

public void showPlaylistDetailView(Playlist playlist) {
    playlistDetailView.setPlaylist(playlist);
    setRoot(playlistDetailView.getRoot());
}

public void showSettingsView() {
    setRoot(settingsView.getRoot());
}
```

The `ViewManager` acts as the central navigation controller.

---

## 6. View Preloading

The purpose of preloading is to trigger CSS processing and layout calculations for views before the user navigates to them.

Current implementation:

```java
public void preloadViews() {
    Parent originalRoot = scene.getRoot();

    for (Parent root : new Parent[]{
            mainMenuView.getRoot(),
            accountView.getRoot(),
            playlistView.getRoot(),
            playlistDetailView.getRoot(),
            settingsView.getRoot()
    }) {
        scene.setRoot(root);

        root.applyCss();
        root.layout();
    }

    scene.setRoot(originalRoot);
}
```

### What happens during preloading?

For each view:

1. The current Scene root is replaced.
2. CSS is applied to the new root.
3. Layout calculations are performed.
4. The next view is processed.

`applyCss()` and `layout()` explicitly trigger CSS and layout processing where possible.

Important limitations:

- Preloading does not guarantee that every descendant has been fully initialized.
- It does not guarantee that all resources have been loaded.
- It does not guarantee that the view has been rendered to the screen.
- It does not eliminate all future layout calculations.

Preloading primarily helps move some initialization work away from the first user navigation.

---

## 7. Startup Sequence

The intended startup sequence uses two separate `AnimationTimer` callbacks.

### Current implementation

```java
stage.setScene(scene);
stage.show();

new AnimationTimer() {
    @Override
    public void handle(long now) {
        stop();

        ViewManager viewManager = new ViewManager(scene);
        viewManager.showMainMenuView();

        new AnimationTimer() {
            @Override
            public void handle(long now) {
                stop();
                viewManager.preloadViews();
            }
        }.start();
    }
}.start();
```

### Execution flow

```text
Main.start()
    |
    v
Initialize Client
    |
    v
Configure Stage and Scene
    |
    v
stage.show()
    |
    v
Start first AnimationTimer
    |
    v
First AnimationTimer.handle()
    |
    +--> stop()
    |
    +--> Initialize ViewManager
    |
    +--> Initialize all views
    |
    +--> Set MainMenuView as Scene root
    |
    v
Start second AnimationTimer
    |
    v
JavaFX continues pulse processing
    |
    v
Second AnimationTimer.handle()
    |
    +--> stop()
    |
    +--> preloadViews()
    |
    +--> Restore original Scene root
    |
    v
Startup initialization completed
```

### Why use two AnimationTimers?

The first timer delays view initialization until after the Stage has been shown and JavaFX has entered its pulse lifecycle.

The second timer schedules preloading for a subsequent animation pulse.

This separates the initial view setup from the preloading operation.

**Important distinction:**

The second `AnimationTimer.handle()` executes during a later pulse, but this alone does not guarantee that the MainMenuView was already rendered and physically presented on the screen.

It guarantees a separation between the two callbacks, not a completed screen presentation between them.

---

## 8. Important JavaFX Concepts

| Concept | Main responsibility |
|---|---|
| JavaFX Application Thread | Executes UI operations and event handlers. |
| Event Queue | Processes scheduled tasks and events. |
| `Platform.runLater()` | Defers execution to the JavaFX Application Thread. |
| Rendering Pulse | Coordinates CSS, layout, animation and rendering updates. |
| `AnimationTimer` | Executes callbacks during animation pulses. |
| `stage.show()` | Requests Stage visibility. |
| `scene.setRoot()` | Replaces the active Scene root. |
| `applyCss()` | Applies CSS to a Node and its descendants where possible. |
| `layout()` | Performs layout calculations for a Parent. |

---

## 9. Architectural Goals

The current architecture aims to achieve:

- Centralized view management.
- Single initialization of each view.
- Reusable views.
- Root-based navigation.
- Reduced initialization overhead during navigation.
- Separation between application startup and view preloading.
- Controlled execution of UI operations on the JavaFX Application Thread.

### Future considerations

Potential improvements:

- Background loading for expensive non-UI resources.
- Incremental view preloading.
- Lazy initialization for rarely used views.
- Separation of UI construction from data loading.
- Measuring startup and navigation performance.
- Avoiding unnecessary CSS and layout recalculations.

---

## 10. Key Takeaways

1. JavaFX UI operations execute on the JavaFX Application Thread.
2. The event queue and rendering pulse are different mechanisms.
3. `Platform.runLater()` does not guarantee a new rendering pulse.
4. `AnimationTimer.handle()` executes during a rendering pulse.
5. `stage.show()` does not synchronously complete rendering.
6. `scene.setRoot()` replaces the active view without creating a new Scene.
7. `applyCss()` and `layout()` can explicitly trigger CSS and layout calculations.
8. Separate AnimationTimer callbacks do not guarantee that an intermediate frame was physically presented.
9. Preloading can reduce future initialization work but does not guarantee that all rendering work is complete.
