# MacroDroid feature inventory

Source: official MacroDroid wiki, <https://wiki.macrodroid.com> (fetched 2026-10-26). Names and categories only; descriptions are our own wording. No MacroDroid code or assets are copied.

Counts from the wiki's "All ..." lists: **130 triggers, 210 actions, 89 constraints** (the wiki home page still says 121 / 202 / 84).

Categories were assigned by keyword rules, not by hand, so some items are misfiled. Tags (permission, Accessibility, ADB/Shizuku, old targetSdk) are filled in only for the MVP candidates; most item pages have no Requirements section, so tags come mainly from the wiki's *Permissions and Special Access*, *Helper App* and *ADB Hack* pages.

## Special access summary (from the wiki)

| Access | Needed by (examples) | How granted |
|---|---|---|
| Accessibility, main service | App Launched/Closed trigger, Recent Apps, Fingerprint Gesture, Volume Button Press, Keyboard Opened/Closed, Screen Off (Android 9+), Take Screenshot, overlays above system apps | Settings -> Accessibility. Restricted settings on sideload Android 13+ |
| Accessibility, UI Interaction | UI Click/Screen Content triggers, UI Interaction, Check Text On Screen, Input Key Event, PIN Unlock | Same, separate service |
| Notification Access | Notification trigger, Notification Present constraint, Notification Interaction/Reply, Media Track Changed, Answer Call | Settings -> Notification access. Restricted settings on sideload |
| Usage Access | legacy App Launched detection, Data Used | Special app access |
| Display over other apps | Floating Text/Button, Custom Scene overlay, dialogs, Dim Screen | Special app access |
| Device Administrator | Failed Login Attempt, Camera Enable/Disable, screen lock (old Android) | Device admin screen. Blocks normal uninstall |
| Modify system settings | Brightness, Screen Timeout, Auto Rotate, Ringtone, Vibrate enable, Font Scale | Special app access |
| WRITE_SECURE_SETTINGS (ADB, Shizuku or root) | Airplane Mode, Mobile Data, Battery Saver, Dark Theme, Location Mode, auto-restart of accessibility services | `adb shell pm grant` |
| All files access | File Changed, Read/Write File, HTTP Request to file | Special app access |
| Schedule exact alarms (Android 12+) | Day/Time, Regular Interval, Calendar Event, Sunrise/Sunset, Stopwatch, Wait actions | Alarms & reminders |
| Do Not Disturb access | Priority Mode/DND action, Volume Change touching DND | Special app access |
| Runtime: Location (incl. "Allow all the time") | Location, Geofence, Cell Tower, Beacon, Wifi SSID, Wifi State constraint | Prompt, then app settings |
| Runtime: SMS, Phone/Call log, Contacts, Calendar, Camera, Microphone | SMS and call triggers/actions, Calendar Event, Take Picture, Record | Prompt |
| Helper app (Android 10+) | Wifi/Bluetooth/Hotspot enable-disable and SSID connect. Universal Helper adds Disable Camera, Shell Script, some System Settings | Separate APK built against old SDK; on Android 14+ Universal Helper installs only via `adb install` |


## Triggers (130)

**Audio & media (10):** Headphones Insert/Remove, Media Button Pressed, Media Button V2, Media Track Changed, Microphone Recording, Music/Sound Playing, Photo Taken, Spotify, Volume Button Long Press, Volume Button Pressed

**Connectivity (17):** Android Wear, Bluetooth Beacon, Bluetooth Event, Data Connectivity Change, Data Used, Hotspot Enabled/Disabled, IP Address Change, NFC Enabled State, NFC Tag, Network Transport Change, Pebble Watch, USB Device Connect/Disconnect, USB Tethering, VPN State Change, Wear OS Complication Click, Wifi SSID Transition, Wifi State Change

**Device & power (21):** Auto Rotate Changed, Battery Level, Battery Saver State, Battery Temperature, Camera In Use, Dark Theme Change, Daydream On/Off, Device Boot, Device Docked/Undocked, Device Unlocked, Failed Login Attempt, Fingerprint Gesture, Keyboard Opened/Closed, Power Button Long Press, Power Button Toggle, Power Connected/Disconnected, Screen Content, Screen On/Off, Screenshot Content, Torch On/Off, Work Profile

**Location & sensors (12):** Activity Recognition, Flip Device, Fold State, GPS Enabled/Disabled, Geofence, Light Sensor, Location, Proximity Sensor, Screen Orientation, Sensor Value, Shake Device, Weather

**Logic & control flow (9):** Macro Enabled, Macro Finished, MacroDroid Drawer Open/Close, MacroDroid Enabled, MacroDroid Icon Long Press Shortcut, MacroDroid Initialised, MacroDroid Mode Change, MacroDroid Variable Change, Stopwatch

**Notifications & apps (14):** App Activity Launched/Closed, App Enabled/Disabled, Application Launched/Closed, Clipboard Change, File Changed, File Opened with MacroDroid, File Shared to MacroDroid, Intent Received, Notification, Notification Bar Button, Recent Apps Opened, Shortcut Launched, Text Shared to MacroDroid, Widget Button

**Telephony & SMS (13):** Call Active, Call Ended, Call Incoming, Call Missed, Call Outgoing, Cell Connection Type Change, Cell Tower Change, Dial Phone Number, Mobile Service Status, Roaming Started/Stopped, SIM Card Change, SMS Received, SMS Sent

**Time & schedule (8):** App Install/Remove/Update, Calendar Event, Day of Week/Month, Day/Time, Regular Interval, Sleep, Sunset/Sunrise, System Time

**UI, overlays & accessibility (10):** Accessibility Service State, Custom Scene Shown/Dismissed, Floating Button, Floating Text Clicked, Floating Text Shown/Hidden, Home Button Long Press, Popup Message, Quick Settings Tile, Swipe Screen, UI Click

**Variables, modes & data (3):** Airplane Mode Changed, Priority Mode/Do Not Disturb, Silent Mode Enabled/Disabled

**Web & integrations (10):** Assistant Activated, Email Received, Google Assistant, HTTP Server Request, Logcat Message, Shizuku Stopped, System Log Entry, Tasker/Locale Plugin, Webhook (URL), Webhook (with response)

**Uncategorized (3):** Autosync Changed, Empty Trigger, System Setting Change

## Actions (210)

**Audio & media (18):** Check Text In Screenshot, Control Media, Mute Microphone, Open Last Photo, Play/Stop Sound, Read Screenshot Contents, Read Sound Level, Record Microphone, Record Video, Ringtone Configure, Set Notification Sound, Share Last Photo, Show Volume Popup, Speak Text, Take Picture, Take Screenshot, Volume Change, Volume Up/Down

**Connectivity (12):** Android Wear, Bluetooth Configure, Bluetooth Tethering, Get Data Used, HotSpot On/Off, Mobile Data On/Off, NFC Enable/Disable, Pebble Watch, USB Tethering, Wear OS Complication, Wifi Configure, Wifi SSID Scan

**Device & power (23):** Auto Rotate On/Off, Battery Saver, Block Screen Touches, Brightness, Camera Enable/Disable, Camera Notification Circle, Dark Theme, Daydream/Screensaver On, Dim Screen, Display Density, Font Scale, Keep Device Awake, Keyboard - Set Default, Keyboard Prompt, PIN Unlock, Reboot/Power Off, Screen On/Off, Set Screen Lock, Silent - Vibrate Off, Summarise Macros/Action Blocks, Torch On/Off, Vibrate, Vibrate Enable/Disable

**Location & sensors (3):** GPS Enable/Disable, Sensor Read, Share Location

**Logic & control flow (14):** Action Block, Cancel Macro Actions, Delete Macro, Enable/Disable Macro, Exit Action Block, Macro Run, MacroDroid Drawer, MacroDroid Settings, Set MacroDroid Icon, Set MacroDroid Mode, Set MacroDroid Notification Text, Stopwatch, Wait Before Next Action, Wait Until Trigger

**Notifications & apps (31):** Android Shortcut, App Enable/Disable, Clear App Data, Clear Notifications, Clipboard Refresh, Configure App Notifications, Display Bubble Notification, Display Notification, Edge Notification Light, File Operation, Fill Clipboard, Get Installed Apps, Get Notifications, Kill Application, Launch App Activity, Launch Application, Launch Home Screen, Launch Shortcut, Launch and Press, Notification Interaction, Notification LED Enable/Disable, Notification Reply, Open File, Read from File, Refresh Widget, Restore Hidden Notifications, Send Intent, Share Text, WhatsApp Send, Widget Button Modify, Write to File

**Telephony & SMS (10):** Answer Call, Call Reject, Clear Call Log, Contact Via App, Forward SMS, Get Contacts, Make Call, Open Call Log, Send SMS, Speakerphone On/Off

**Time & schedule (7):** Alarm Clock, Calendar - Add Event, Force Location Update, Get Calendar Events, Say Current Time, Set Location Update Rate, Set Screen Timeout

**UI, overlays & accessibility (23):** Accessibility Service, Animation Overlay, Capture Next Click X,Y, Check Text On Screen, Clear MacroDroid Dialog, Display Custom Scene, Display Dialog, Floating Button Configure, Floating text, Get Text From View Id, Hide Custom Scene, Input Key Event, Kill Background Process, Option Dialog, Overlay Bar, Popup Message, Press Back Button, Read Screen Contents, Selection Dialog, Set Button Bar Image, Touch Screen, UI Interaction, Voice Input

**Variables, modes & data (13):** Airplane Mode On/Off, Array Manipulation, Car Mode, Clear Dictionary/Array Entry, Clear Variables, Delete Variable, Demo Mode, Immersive Mode, JSON Output, JSON Parse, Location Mode, Priority Mode / Do Not Disturb, Set Variable

**Web & integrations (18):** AI LLM Query, Clear Log, Export Log, Export Macros, HTTP Request, HTTP Server Response, Image Description, Import Macros, Java Code, JavaScript Code, Log Event, Open MacroDroid Log, Open Website, Send Email, Send Webhook Response, Set Digital Assistant, Shell Script, Tasker/Locale Plugin

**Uncategorized (38):** Action Group, Ambient Display, Authenticate User, Auto Sync On/Off, Check Image on Screen, Check Pixel Colour, Configure Quick Tile, Confirm Next, Connectivity Check, Create Chart, Disable MacroDroid, Empty Action, Enable/Disable Categories, Enable/Disable Trigger, Encrypt/Decrypt Text, Expand/Collapse Status Bar, Force Screen Rotation, Generate QR Code, Get Light Level, Goto, Heads-up Enable/Disable, Invert Colours, Proofreading, Read QR Code, Rewrite Text, Samsung Routines, Secure Settings, Set Wallpaper, Set language, Summarise Text, Sync Account, System Setting, Terminate Running Instance, Text Manipulation, Text from Image (OCR), Translate Text, UDP Command, Voice Search

## Constraints (89)

**Audio & media (6):** Microphone Recording, Music Active, Notification Volume, Ringer Volume, Speaking Text, Volume Level

**Connectivity (12):** Bluetooth State, Data Used, Headphone Connection, IP Address, Mobile Data On/Off, NFC State, Pebble Watch, USB Device Connection, USB Tethering State, VPN State, Wifi HotSpot State, Wifi State

**Device & power (15):** Auto Rotate, Battery Level, Battery Saver State, Battery Temperature, Brightness, Camera In Use, Camera Notification Circle Showing, Dark Theme, Device Locked/Unlocked, Keyboard Showing, Power Connected, Rooted Device, Screen On/Off, Torch On/Off, Work Profile

**Location & sensors (8):** Device Facing, Device Orientation, Fold State, GPS State, Geofence (Location), Light Sensor, Proximity Sensor, Sensor Value

**Logic & control flow (11):** Action Block Invocation Method, Macro Invocation Method, Macro Running, Macro(s) Enabled/Disabled, Macro(s) Invoked/Not Invoked Recently, MacroDroid Drawer State, MacroDroid Mode, MacroDroid Variable, Stopwatch, Trigger Enabled, Trigger Fired

**Notifications & apps (7):** App Enabled/Disabled, Application Installed, Application Running, Clipboard Contents, Edge Notification Light Showing, Launcher in Foreground, Notification Present

**Telephony & SMS (6):** Call State, Cell Towers, Is Roaming, Mobile Service Status, Roaming Enabled, Speakerphone On/Off

**Time & schedule (6):** Calendar Entry, Day of the Month, Day of the Week, Sunrise/Sunset, Time Since Boot, Time of Day

**UI, overlays & accessibility (4):** Accessibility Service State, Custom Scene, Floating Button, Floating Text

**Variables, modes & data (3):** Airplane Mode, Location Mode, Priority Mode / Do Not Disturb

**Web & integrations (2):** ADB Hacked, Shizuku State

**Uncategorized (9):** AND / OR / XOR / NOT, Ambient Display State, Auto Sync, Category Enabled/Disabled, Compare Values, Month of the Year, Phone Ringing, Quick Tile State, System Setting

## MVP candidates

Pool is larger than the target (about 5 triggers, 5 actions, 3 constraints). **Pick** marks my recommendation; strike or keep. Tags marked *(inferred)* are not stated on the wiki.

### Triggers

| Pick | Item | Permission / access | Accessibility | ADB / Shizuku | Old targetSdk | Why |
|---|---|---|---|---|---|---|
| yes | [Day/Time](https://wiki.macrodroid.com/wiki/index.php/Trigger:_Day/Time) | Schedule exact alarms (Android 12+) | no | no | no | Core scheduling, the app's name. With targetSdk 28 the exact-alarm gate may not apply (verify on Pixel) |
| yes | [Device Boot](https://wiki.macrodroid.com/wiki/index.php/Trigger:_Device_Boot) | `RECEIVE_BOOT_COMPLETED` *(inferred)* | no | no | no | Proves the foreground service survives reboot |
| yes | [Battery Level](https://wiki.macrodroid.com/wiki/index.php/Trigger:_Battery_Level) | none listed | no | no | no | Broadcast-driven, no special access |
| yes | [Power Connected/Disconnected](https://wiki.macrodroid.com/wiki/index.php/Trigger:_Power_Connected/Disconnected) | none listed | no | no | no | Simple state-change broadcast |
| yes | [Notification](https://wiki.macrodroid.com/wiki/index.php/Trigger:_Notification) | Notification Access | no | no | no | Exercises the special-access path and Android 13+ restricted settings onboarding |
| no | [Regular Interval](https://wiki.macrodroid.com/wiki/index.php/Trigger:_Regular_Interval) | Schedule exact alarms (Android 12+) | no | no | no | Same engine path as Day/Time; add later |
| no | [Screen On/Off](https://wiki.macrodroid.com/wiki/index.php/Trigger:_Screen_On/Off) | none listed | no | no | no | Cheap, good second broadcast trigger |
| no | [Wifi State Change](https://wiki.macrodroid.com/wiki/index.php/Trigger:_Wifi_State_Change) | Location ("Allow all the time") + Location Services on 8.1+ | no | no | helper for Android 10+ features | Defer: location permission and helper complexity |

### Actions

| Pick | Item | Permission / access | Accessibility | ADB / Shizuku | Old targetSdk | Why |
|---|---|---|---|---|---|---|
| yes | [Display Notification](https://wiki.macrodroid.com/wiki/index.php/Action:_Display_Notification) | Android 13+ notification permission *(inferred)* | no | no | no | Visible output for every demo macro |
| yes | [Popup Message](https://wiki.macrodroid.com/wiki/index.php/Action:_Popup_Message) | none for toast; Display over other apps for custom popup | no | no | no | Cheapest action to test the engine |
| yes | [Vibrate](https://wiki.macrodroid.com/wiki/index.php/Action:_Vibrate) | `VIBRATE` *(inferred)* | no | no | no | Easy to verify on device |
| yes | [Set Variable](https://wiki.macrodroid.com/wiki/index.php/Action:_Set_Variable) | none | no | no | no | Forces the variable model into the engine design early |
| yes | [Torch On/Off](https://wiki.macrodroid.com/wiki/index.php/Action:_Torch_On/Off) | Camera runtime permission on some devices | no | no | no | Hardware action with a possible permission prompt |
| no | [Log Event](https://wiki.macrodroid.com/wiki/index.php/Action:_Log_Event) | none | no | no | no | Good debugging aid; add with the engine |
| no | [Volume Change](https://wiki.macrodroid.com/wiki/index.php/Action:_Volume_Change) | Do Not Disturb access when touching DND state | no | no | no | Defer |
| stretch | [Wifi Configure](https://wiki.macrodroid.com/wiki/index.php/Action:_Wifi_Configure) | Android 10+: Helper APK, or root / Shizuku / fake UI touches | maybe (fake UI touches) | optional | **yes** | The one that tests the targetSdk 28 bet on SDK 36 |

### Constraints

| Pick | Item | Permission / access | Accessibility | ADB / Shizuku | Old targetSdk | Why |
|---|---|---|---|---|---|---|
| yes | [Time of Day](https://wiki.macrodroid.com/wiki/index.php/Constraint:_Time_of_Day) | none | no | no | no | Pairs with Day/Time; tests spans past midnight |
| yes | [Battery Level](https://wiki.macrodroid.com/wiki/index.php/Constraint:_Battery_Level) | none | no | no | no | Simple numeric comparison |
| yes | [Screen On/Off](https://wiki.macrodroid.com/wiki/index.php/Constraint:_Screen_On/Off) | none | no | no | no | Simple state check |
| no | [Wifi State](https://wiki.macrodroid.com/wiki/index.php/Constraint:_Wifi_State) | Location ("Allow all the time"), helper on Android 10+ | no | no | helper | Defer with Wifi trigger |

## Open questions

1. Is Wifi Configure on Android 16 with targetSdk 28 still functional? The wiki says Android 10+ needs the helper, root, Shizuku or fake UI touches. This is the main risk behind the single-app, targetSdk 28 decision; test it on the Pixel before relying on it.
2. Are SMS and call features in scope? They need runtime permissions and, for sending, extra care.
3. Do exact alarms need the "Alarms & reminders" grant at targetSdk 28 on Android 16? Verify on device.
