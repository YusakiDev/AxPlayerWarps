# Local plugin dependencies

Place the following jar in this directory so Maven can resolve the `system` scoped dependency declared in `pom.xml`:

- `RoyaleEconomyAPI.jar` — RoyaleEconomy API (qKing12). Obtain it from the RoyaleEconomy distribution channel you use in production.

Keep the filename exactly as listed so the `systemPath` entry in `pom.xml` resolves correctly. If you migrate to a different API build, update both the file name and the dependency declaration to stay in sync.
