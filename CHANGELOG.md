# Pre-PAT branch off

```mermaid
---
title: Example Git-Graph of J3Engine at PAT branch off
---

gitGraph:
    
    commit id:"(previous commits)"
    commit id:"de0a781"
    commit id:"1fcb8bd"
    branch pat
    commit id:"(no commit here, go to 583e875)"
    checkout main
    commit id:"fccb43b"
    checkout pat
    merge main id:"583e875"
    checkout main
    commit id:"e0ffde4"
    commit id: "c1c69bd"
    checkout pat
    commit id:"752fd0e"
    checkout main
    commit id: "2122b46"
    commit id: "2f09915" tag: "1.0.0"
    commit id:"(more commits )"
    checkout pat
    commit id:"(more commits)"
```

> For context, the PAT branch and the main branch are almost identical in code, however from v1 onwards they differ so the following and
alot more other features are within both: (i cant list all since i didnt keep a changelog, but its alot)

> The main branch itself used to be the PAT.

This has a lot of things from the over a year of dev so like yeah ill briefly mention

* Properties panel to viewe and edit the properties of objects
* Grid2DPanel to draft 2d construction in a 3d plane
* Commands (More so tools) which feature:

  * transform command with scale, rotate, translate and quick-translate
  * camera command with info subcommands and orbit
  * measure command
  * extrude
  * join
  * create
  * prism
  * help
  * explode
  * engine
  * etc...
* Documentation in-app parsed from readable markdown that can either be opened in the app or within any other standard markdown reader (with some quirks)
* Tutorial/Guide
* Projects frame to make a new project, start the tutorial, pin recent projects or the debug project
* context menu in the engine frame itself with some quick commands
* refactor toolbox to include some stats about your CPU
* make all (for the most part) colouring be consistent with J3Engine themes
* persistant user settings
* command hints and suggestions along with right click autocomplete
* menu bar with some quick actions
* make logging a lot more verbose
* Refactor old implementation of GObject drawing itself to instead compose of other smaller geometry that's completely detached from the GObject machinery
* fix a lot of command palette flashing bugs and UI tearing (I blame swing)
* and a lot more of core J3Engine.

# v1.0.0

* Refactor a lot of stuff to use jar resources stream
* Completely purge all database related IO
* Remove all mention of a user table or remembered user 
* Refactored themes to not be database backed anymore as PAT chains have been relinquished.
  * Engine defaults are an enum and themes have specialised classes
  * Users can now define custom J3Engine themes that persist on disk
* Remove Signup/Login and all auth stuff since we are released from the shackles that is the PAT
* Refactored Main from its old Login frame stuff to be an actual Main class

# v1.1.0

* .msi build with all windows configuration as an app and project file stuff so you can access easily without having to run the shaded jar (shaded jar is still included)
* Fix bug where copy/paste revealed GPoint's equals was not really an equals
* Add curve support to properties filter as it was supposed to
* Add main startup with a project file for msi support. basically skips the entire projects frame opening and immediately goes to splash text
* fix some theme changer stuff not working
* begin back integrated Jaiva! because why not

# v1.2.0 Macros!

* Change `.msi` build to be per user (as the J3Engine user files are per-user too)
* Add Custom keybind utility dialog since swing doesn't have one for some odd reason
* Add Macros which record (almost) all user input to replay via keybind
  * Added a main `macro` command with a `record`, `run`, `end` and `list` subcommands.
  * Added macros menu to the settings menu which manages macros' keybinds (although you can quick access the menu via the menu bar using the ALT+M accelator)
  * Macros persist on disk and can be key-bound to any key which J3Engine does not use already for global keys or accelerators
* Add Error Dialogue to better allow describing errors and linking to the log output when the engine closes (optional) (not implemented yet)
* Make SemiStatefulCommand responsible for firing the StatefulCommandFinished event so even commands which aren't fully stateful still emit the event when they release said state
  * Fix bug where some stateful commands may not release keys if another was run in quick succession. (One shot key order change)
  * Removed unused ActionEvent from all implementations. I seriously dont know why it was even in the methods like it was NEVER used.
  * Further make all implementors of KeyedStatefulCommand instead fire events only after they have confirmed stateliness release
* Change ordering of one shot J3Keys. They are now removed from the keybinds then their callbacks are called.
* Fix bug where when a project file fails to load the splash text shows up on top of the error message
* update selection event payload to include the coordinates of the cursor to make the selection rectangle
* Make Camera participate in events by firing its own event when it updates
* Trying to save an empty project now alerts the user that they are saving absolute jack shit
* Continue JavaDoc stuff for completeness
* Remove dangling PAT error codes (see PAt branch)
* Added new Camera Movement event payload with it's event type. Currently only macros consume but any listener can now listen for camera changes.
  * Movement keys `W`, `A`, `S`, `D`, `Q` and `E` use a new specialised method which does not emit an event. Only when the key is explicit released does it recall the normal method which does emit an event. Allowing long key presses to only emit a single event
* Added Github workflow to publish JavaDoc site with all public, private, protected and package-private classes, fields and methods to github pages cuz why not
* Removed unused background music from resources. Cluttering build
* Change `jaiva` import to be of the released github version such as to allow JavaDoc to build and not the locally installed version.

# v2.0.0 PF4, Grid2d, Tests, Polygons & Polylines

## Repo

* Added:
  * `CONTRIBUTING.md`
  * `dcouments/Architecture.md`
  * Github Issue Templates for feature requests and bugs
  * GNU GPLv3 license

## 2.0.0

* Fix bug where curves could not be moved in point/tri mode
* Change `ConversionProperties` to be `Conversion` and add `ConversionWithOffset` and an `Offset` class for converting between `ScreenPoint` and `CartesianPoint`
* Grid2dPanel updates
  * Grid2dPanel now uses `ConversionWithOffset` such as to allow panning the canvas
  * Grid2dPanel has been split into `Grid2dPanel` and `GridManager` to alleviate responsibilities off of `Grid2dPanel`
  * Grid2dPanel now allows panning the canvas (using any mouse button that isnt LEFT click)
  * the X and Y vectors are now drawn at the centre to visualize the scaling of the actual plane in 3d
  * Grid2dPanel now shows points which intersect the plane and allow clicking and using them like any point (if you click the Query button)
  * Grid2dPanel now has 9 Spinners for each component of the origin, v1 and v2 vectors respectively
  * Grid2dPanel correctly labels itself Grid2dPanel and not the history panel
* The following have since been moved to `io.github.yetnt.utils`
  * Introduce QuadFunction
  * Introduce Colours utility for adding an alpha to colours and ReactivePoint in relation to Grid2dPanel
* Introduce REACTIVE_POINT_INVALIDATED and its own payload.
* Begin Testing Framework work
  * Add `J3DTest` to ping `StaticRefs`
  * Update `Logger` to be aware of Testing context to allow lovely CLI output
  * Added Tests for:
    * Parsing utilities
    * Copying `GObject` references
    * Theme Updater
* Fixed bug where, removing a `GPoint` from a copy list didnt actually guarantee
 that it may or may not be made later
* Abstracted `Executor`'s functional looking syntax into a generic `Artefact`
interface
  * This is also for future tests to make custom artefacts
* Fixed bug where `CopyProperties` handled it's `InvalidCopyException`
instead of passing it up the chain
* Remove `PasswordHasher`. Idk how it survived this long when PAT has been long gone.
* Change responsibility of `J3DPanel` running an `Artefact` to be in `EngineFrame`
  * As a result `StaticRefs` no longer has `getArtefact` or `registerArtefact`
* Added future capability to `Main` via `Main#test(Artefact)`
* Removed `Parsing.removeCCol` in favour of `io.github.yetnt.utils.builder.AnsiColour.remove`
* Removed `JarPath` in favour of `com.yetnt.io.JarPath`
* Added public test flag in `StaticConfig` such that everything can be aware
of the current testing environment.
* Change look and feel (to FlatDarkLaf) which fixes ALOT of things
  * Removes all fucking ass Nimbus shit.
  * JMenu and OS window title bar are now unified
  * UI is a bit smaller, may fix
  * Buttons, combo boxes, scrollbars, now look modern
* Start implementing polygon shi
* Fix back face culling
* Update to Jaiva v7
* Update to latest ytils
* Add Jetbrains annotationz
* Fix bug where context menu was unclickable when opened.
* New `GPolygon`
* New `GPolyline`
* Add `CapableEvent(Listener/Emitter)`
* All *Events* have been renamed to *Publish/Subscribe/Notification*
  * `com.j3d.engine.react.events` has moved to `com.j3d.engine.react.pubsub`