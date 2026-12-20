# Inventor Tech Cloud Drive for Windows

## Run or install

- Run `Inventor Tech Cloud Drive.exe` from its application folder. Keep the surrounding `app` and `runtime` directories with the executable.
- To install, open `Inventor Tech Cloud Drive-1.8.1.msi` and launch the app from Start. The installer is built for 64-bit Windows.
- Exit a running copy of Inventor Tech or Inventor Tech Cloud Drive before switching builds. The app uses the existing Inventor Tech Cloud Drive data directory and single-instance lock. Keep a backup of your existing data and follow the original Inventor Tech Cloud Drive recovery guidance in the README.
- On a fresh profile, follow the existing Telegram setup. Use ordinary folders in My Drive to organize employee and department documents.

## Build from source

From the project root in PowerShell, set the path to a full JDK 21 containing `jpackage.exe`. Use the Android SDK configuration in the upstream README when building Android.

```powershell
$inventorBuildJdk = 'C:\Program Files\Eclipse Adoptium\jdk-21'
.\gradlew.bat :desktop:createDistributable :desktop:packageMsi "-PdesktopJavaHome=$inventorBuildJdk" --max-workers=1
.\gradlew.bat :ui:desktopTest :shared:desktopTest --max-workers=1
```

Gradle writes the launchable application under `desktop/build/compose/binaries/main/app` and the installer under `desktop/build/compose/binaries/main/msi`.

## Source map

| Area | Files |
| --- | --- |
| Branding and Windows packaging | `desktop/build.gradle.kts`, `desktop/icons/InventorTech.ico`, `desktop/src/main/composeResources/drawable/app_icon.png`, `desktop/.../Main.kt`, `ui/.../inventor_logo.png`, `ui/.../strings.xml`, `AboutSection.kt` |
| Desktop shell and appearance | `MainScaffold.kt`, `DesktopSidebar.kt`, `DesktopCommandBar.kt`, `Theme.kt`, `Type.kt`, `Inventor Tech Cloud DriveApp.kt`, `AppViewModel.kt` |
| Dashboard, file search, and navigation | `DesktopDashboard.kt`, `HomeScreen.kt`, `HomeViewModel.kt`, `AppNavHost.kt`, `Route.kt`, `SearchViewModel.kt` |
| File manager and information | `FilesScreen.kt`, `FilesViewModel.kt`, `FilesContent.kt`, `FilesFabBinding.kt`, `FileListItem.kt`, `FolderGlyph.kt`, `FileInfoSheet.kt`, `GlassModalBottomSheet.kt` |
| Sign-in, settings, transfers, and previews | `OnboardingScreen.kt`, `OnboardingPage.kt`, `StepHeader.kt`, `WelcomeStep.kt`, `SettingsScreen.kt`, `TransfersScreen.kt`, `TransfersViewModel.kt`, `TransferRow.kt`, `DesktopPreviewScreen.kt` |
| UI regression coverage | `DesktopDashboardTest.kt` |

## Drive data and attribution

Home uses the active drive’s indexed files, visible folders, favorites, remote byte count, and transfer queue. Recent files are ordered by when they were added, which is the recency tracked by the existing repository. The app can report stored bytes. Telegram supplies no drive quota or free-space figure to this interface.

Owned and maintained by Inventor Tech. See the [license](../LICENSE) and [project README](../README.md).
