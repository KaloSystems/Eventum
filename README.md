# Eventum

A lightweight, modular event framework for Paper servers and Minecraft networks.

Create, manage, start, and stop isolated events without mixing temporary
event functionality into your main server setup.

---

## ✦ Features

- 🧩 **Modular Events** — Keep event-specific functionality separated from your main plugins.
- ▶️ **Runtime Control** — Start and stop events whenever you need them.
- 📦 **Isolated Structure** — Every event has its own directory and configuration.
- ⚙️ **Event Configuration** — Configure each event using its own `event.json`.
- 🔄 **Lifecycle Management** — Events have clear `Created`, `Loaded`, `Running`, and `Stopped` states.
- 🌍 **World Management** — Automatically load and unload worlds per event.
- 🔐 **Permissions** — Built-in permissions for administrative control.
- 💬 **Smart Commands** — Simple commands with tab completion.
- 📋 **Event Information** — Easily list and inspect your available events.
- 🌐 **Network Ready** — Designed with Minecraft networks in mind.
- 🪶 **Lightweight** — Minimal overhead with a focus on simplicity.
- 🧑‍💻 **Developer API** — Build your own modular Eventum components.

---

## 📋 Requirements

- Paper
- Minecraft 1.21+
- Java 21+

---

## 📦 Event Structure

Each Eventum event lives inside its own directory:

```
plugins/
└── Eventum-Core/
    └── events/
        └── summer/
            ├── event.json
            ├── world/          ← optional: world data
            └── plugins/        ← reserved for future modules
```

The `event.json` contains the event's basic information and configuration.

The `world/` directory is optional. If present, its contents are copied
to the server root when the event starts for the first time.

The `plugins/` directory is reserved for modules belonging to that event.

---

## ⚡ Event Lifecycle

```
Created
   ↓
Loaded
   ↓
Running
   ↓
Stopped
```

Starting an event activates it and loads its world (if configured).
Stopping an event shuts it down and unloads the world again.

---

## 🛠 Commands

| Command | Description |
|---|---|
| `/eventum create <id> <name>` | Create a new event |
| `/eventum list` | List all events |
| `/eventum info <id>` | Show event details |
| `/eventum start <id>` | Start an event |
| `/eventum stop <id>` | Stop an event |
| `/eventum reload [id]` | Reload all events or a single event |

**Alias:** `/events`

---

## 🔐 Permissions

| Permission | Description |
|---|---|
| `eventum.admin` | Full access to Eventum |
| `eventum.create` | Create events |
| `eventum.list` | List events |
| `eventum.info` | View event information |
| `eventum.start` | Start events |
| `eventum.stop` | Stop events |
| `eventum.reload` | Reload events |

`eventum.admin` grants access to all Eventum commands.

---

## ⚙️ event.json

```json
{
  "id": "summer",
  "name": "Summer Event",
  "version": "1.0.0",
  "description": "Das große Summer Event 2026",
  "world": {
    "name": "summer_world",
    "environment": "NORMAL",
    "generator": null,
    "unload_on_stop": true,
    "save_on_stop": true,
    "fallback_world": "world"
  },
  "modules": []
}
```

The `world` block is optional. If omitted, no world is loaded or unloaded.

| Field | Description |
|---|---|
| `name` | Name of the world to load |
| `environment` | `NORMAL`, `NETHER`, or `THE_END` |
| `generator` | Custom generator plugin (optional) |
| `unload_on_stop` | Unload the world when the event stops |
| `save_on_stop` | Save the world before unloading |
| `fallback_world` | World players are teleported to on stop |

---

## 🌍 World Behaviour

| Scenario | Behaviour |
|---|---|
| `world/` folder exists in event directory | Copied to server root on first start |
| World already exists in server root | Loaded directly, no copy |
| No folder exists anywhere | New world is generated via WorldCreator |
| Event stops | Players teleported to fallback, world unloaded |
| `unload_on_stop: false` | World stays loaded after stop |
| `save_on_stop: false` | World is unloaded without saving |

---

## 🧩 Why Eventum?

Without Eventum, temporary features often end up scattered across plugins:

```
MainPlugin
├── SummerEvent
├── HalloweenEvent
├── ChristmasEvent
└── TemporaryFeature
```

With Eventum, everything is isolated:

```
Eventum
└── events/
    ├── summer/
    ├── halloween/
    ├── christmas/
    └── special-mode/
```

---

## 🌐 Built for Networks

Perfect for:

- 🎃 Seasonal events
- 🎄 Holiday events
- 🎮 Temporary game modes
- 🌍 Network-wide events
- 🏆 Community events
- ✨ Limited-time features
- 🧪 Experimental gameplay
- 📅 Scheduled events

---

## 🔧 Building

```bash
git clone https://github.com/YOUR_USERNAME/Eventum.git
cd Eventum
mvn clean package
```

The plugin JAR is located at:

```
eventum-core/target/eventum-core-0.1.0-SNAPSHOT.jar
```

---

## 🧑‍💻 Developer API

Other plugins can access the Eventum API via Paper's `ServicesManager`:

```java
RegisteredServiceProvider<EventumAPI> provider =
    Bukkit.getServicesManager().getRegistration(EventumAPI.class);

if (provider != null) {
    EventumAPI api = provider.getProvider();
    api.getEvent("summer").ifPresent(event -> {
        // ...
    });
}
```

---

## 🚧 Development

Eventum is actively developed.

The current release provides the core event management system and the
foundation for modular event development.

The Eventum API and event module system will continue to expand, giving
developers more tools to create powerful and self-contained events.

---

## 🤖 AI Disclosure

Parts of Eventum's code and project materials were developed with the
assistance of generative AI.

The project is actively reviewed, tested, and developed to ensure the
quality and reliability of the final implementation.
