# TicTacToe Web Service (Spring Boot)

The backend of a two-player Tic Tac Toe game. It manages the rooms, checks the game rules, and saves every move in text files.

This is the Spring Boot version of the original Java 8 web service that ran on Payara.

- **Java** 25
- **Spring Boot** 4.2.1 (Web MVC, Validation, Actuator, WebSocket)
- **Build** Maven Wrapper (`mvnw`)
- **Storage** Flat files

## How to run

You need JDK 25. Maven is included.

**Windows (PowerShell)**

```powershell
$env:JAVA_HOME = "C:\path\to\jdk-25"
.\mvnw.cmd clean verify
.\mvnw.cmd spring-boot:run
```

**macOS / Linux**

```bash
export JAVA_HOME=/path/to/jdk-25
sh mvnw clean verify
sh mvnw spring-boot:run
```

Then open <http://localhost:8081/actuator/health>. It should show `"status": "UP"`.

## Settings

These are in `src/main/resources/application.properties`.

| Setting | Default | What it is |
|---|---|---|
| `server.port` | `8081` | Port of the service |
| `spring.threads.virtual.enabled` | `true` | Each request runs on a virtual thread |
| `app.records.path` | `records` | Folder where the files are saved |
| `app.cors.allowed-origins` | `http://localhost:5173,http://127.0.0.1:5173` | Web apps that can call the service |

## Endpoints

### Games

| Method | Path | What it does |
|---|---|---|
| POST | `/api/v1/games/save` | Save one move |
| GET | `/api/v1/games` | List all games (paged) |
| GET | `/api/v1/games/{gameid}` | Get the moves of a game, oldest first |

### Players

| Method | Path | What it does |
|---|---|---|
| GET | `/api/v1/players` | List all players, most recently active first (paged) |
| GET | `/api/v1/players/{playerid}/games` | List the games of a player, newest first (paged) |

### Rooms

| Method | Path | What it does |
|---|---|---|
| POST | `/api/v1/rooms` | Create a room |
| GET | `/api/v1/rooms` | List the open rooms (paged) |
| GET | `/api/v1/rooms/{code}` | Get the players, board, turn, result and scores |
| POST | `/api/v1/rooms/{code}/join` | Join as the second player |
| POST | `/api/v1/rooms/{code}/players/{playerid}/character` | Pick a character |
| POST | `/api/v1/rooms/{code}/players/{playerid}/ready` | Turn ready on or off |
| POST | `/api/v1/rooms/{code}/players/{playerid}/start` | Start the game (host only) |
| POST | `/api/v1/rooms/{code}/players/{playerid}/restart` | Clear the board and restart the round |
| POST | `/api/v1/rooms/{code}/players/{playerid}/rematch` | Ask for the next round (starts when both ask) |
| POST | `/api/v1/rooms/{code}/players/{playerid}/away` | The player's page was closed |
| POST | `/api/v1/rooms/{code}/players/{playerid}/back` | The player came back |
| POST | `/api/v1/rooms/{code}/players/{playerid}/leave` | Leave the room |

A player who is away for 10 seconds is removed from the room.

### Pages

Paged lists accept `page` (starts at 0) and `size` (1 to 50, default 10):

```
GET /api/v1/games?page=0&size=10
```

```json
{
  "list": [{ "gameid": "11111111-1111-4111-8111-111111111111" }],
  "page": 0,
  "size": 10,
  "totalItems": 1,
  "totalPages": 1,
  "msg": "Records found."
}
```

### Example: save a move

`location` is the cell number, from 0 (top left) to 8 (bottom right).

```json
{
  "gameid": "11111111-1111-4111-8111-111111111111",
  "playerid": "22222222-2222-4222-8222-222222222222",
  "playerName": "Ana",
  "symbol": "X",
  "location": 4,
  "datesave": "2026-12-24 16:00:00"
}
```

## Live updates (WebSocket + STOMP)

Connect to `ws://localhost:8081/ws`, then subscribe to a topic. The service only sends updates here. All actions still use the REST endpoints.

| Topic | Sent when | Message |
|---|---|---|
| `/topic/rooms` | A room is created or changed | The first page of open rooms |
| `/topic/rooms/{code}` | The room changes or a move is saved | The room with its board, turn, result and scores |

## Status codes

| Code | When |
|---|---|
| 200 | The request worked |
| 201 | A room was created |
| 204 | The list or page is empty |
| 400 | The request is invalid or breaks a game rule |
| 404 | The game, player, room or path doesn't exist |
| 405 | Wrong HTTP method |
| 415 | The request body is not JSON |
| 500 | Unexpected error (the reason is only in the server log) |

Every error has the same format. `details` is left out when there is nothing to add.

```json
{
  "msg": "Record could not be saved.",
  "details": ["Location already taken."]
}
```

## Project structure

```
controller -> service (interface + impl) -> repository (interface + impl) -> files
```

| Package | Job |
|---|---|
| `config` | CORS and WebSocket settings |
| `controller` | Receives the requests and calls the services |
| `constant` | The success and error messages |
| `dto` | What the API receives and returns, grouped by game, player and room |
| `enums` | Fixed values, such as the symbol and the room status |
| `event` | Announces that a room changed or a move was saved |
| `exception` | Custom exceptions and the global exception handler |
| `listener` | Listens to the events and sends live updates |
| `mapper` | Converts between models and DTOs |
| `model` | The stored data |
| `repository` | Reads and writes the files |
| `rules` | Tic Tac Toe rules and room rules |
| `service` | The logic of the app |
| `util` | Small shared helpers |
| `validation` | Checks for the page number and page size |

## Saved files

```
records/
  games/<gameid>.txt       one line per move
  players/<playerid>.txt   one game ID per line
  rooms/<code>.txt         the room, then its players
```

The board is not saved in the room file. It is built from the moves of the current game.

## What changed from the old web service

| Java 8 + Payara | Spring Boot 4 + Java 25 |
|---|---|
| Deployed as a WAR on Payara | Runs by itself with built-in Tomcat |
| JAX-RS (`@Path`, `@GET`) | Spring MVC (`@RequestMapping`, `@GetMapping`) |
| `javax.*` | `jakarta.*` |
| Settings in `web.xml` | Settings in `application.properties` |
| Custom CORS filter | `WebMvcConfigurer` |
| Several exception mappers | One `@RestControllerAdvice` |
| Custom health endpoint | Actuator (`/actuator/health`) |
| 404 for empty lists, no pages | 204 for empty lists, with pages |
| No room endpoints | Room endpoints with live updates |

## Postman

Import `postman/tictactoe-springboot-ws.postman_collection.json` and run the whole collection in order. It has 62 requests, including the error cases.
