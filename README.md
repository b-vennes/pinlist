# Pinlist

Make lists of Pinball tables with high-performance search!

## Frontend Development

Open three terminal sessions and run the following:

1. `sbt` -- use the `app / fastOptJS` task to generate the JS code
2. `deno task tw -w` -- automatically build CSS with Tailwind when files are
   changed
3. `deno task dev` -- run the dev server and automatically refresh when JS
   source is changed

## Backend Development

Open two terminal sessions and run the following:

1. `sbt` -- use the `api / stage` task to generate the native API application
   script
2. On Mac/Linux run `./api/target/universal/stage/bin/pinlist-api`. On Windows
   run `.\api\target\universal\stage\bin\pinlist-api.bat`.

## Altogether Now!

Run all the stuff from the frontend and backend sections, plus:

`caddy run -c ./caddy/dev/Caddyfile`

This command requires having [Caddy](https://caddyserver.com/) installed.

## Can't it be easier?

Ideally, I'd like to have a Docker compose file which does all the above all at
once. Stay tuned!

1. `bash ./scripts/build-app-docker.sh`
2. `docker compose up`
