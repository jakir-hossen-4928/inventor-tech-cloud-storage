# Inventor Tech Cloud Drive verification

Verified on Windows on December 20, 2026, using the project’s Gradle wrapper and a full JDK 21 for Windows packaging.

| Check | Result |
| --- | --- |
| `:desktop:createDistributable` and `:desktop:packageMsi` | Passed. The application executable and MSI were generated. The MSI was left uninstalled. |
| Packaged Windows startup | Passed. The packaged executable opened with the supplied icon and branded title. It reopened the existing Telegram session and listed its drive data. |
| Isolated Windows startup | Passed. A second launch explicitly redirected the app profile to an empty directory. The welcome and API access screens opened with the new branding, and the empty credentials form kept Continue disabled. |
| `:ui:desktopTest` | 55 tests passed. The dashboard fixture checked drive values, folder activation, search input, sidebar collapse and expansion, and the commands available at 520 dp. A settings fixture verified category navigation. |
| `:shared:desktopTest` | 338 tests passed, including local coverage for backup, transfer queues, encrypted upload round trips, and existing data migrations. |
| `:ui:compileAndroidMain` | Passed. Android was checked at compile time. |

The first smoke launch used the existing profile despite the intended isolation. The screenshot from that run was removed from the deliverables. Clean-profile screenshots show blank credential fields. Dashboard and Settings screenshots come from test fixtures.

Fresh Telegram sign-in, live upload and download, live backup and encryption, and a complete set of authenticated-screen screenshots remain unverified. The desktop suites cover selected presentation and local behavior. The build still reports an existing Coil and Skiko version mismatch, plus Kotlin deprecation warnings.

## Reproduce

```powershell
.\gradlew.bat :ui:desktopTest :shared:desktopTest :ui:compileAndroidMain --max-workers=1
.\gradlew.bat :desktop:createDistributable :desktop:packageMsi "-PdesktopJavaHome=$inventorBuildJdk" --max-workers=1
```

Set `INVENTOR_TECH_QA_SCREENSHOTS` to an output directory before running the desktop tests to export the dashboard and Settings fixture screenshots. Use [the Windows guide](INVENTOR-TECH-WINDOWS.md) for JDK and installer instructions.
