# Open PEP

**English** | [Deutsch](README.de.md)

Open PEP is an embeddable framework for enforcing access decisions in front of applications and APIs, currently in its
specification phase. It is meant to check who is calling, obtain a decision, let through only what has been allowed and
record what was actually enforced. Users choose the protocol at the entrance and the decision point themselves by
selecting adapters. It is planned as a set of libraries for Kotlin/JVM; the domain core needs no separate server.

Open PEP is part of IDA (Identity Driven Architecture). PEP stands for policy enforcement point.

> **Status: early development. There is no usable function and no release yet.** The requirements specification has been
> accepted; the technical specification and the architecture view are in place. All capabilities below describe the
> goal. Project documents are written in German.

## Why Open PEP?

Many applications build their own access checks, and each does it a little differently. A decision point can answer
whether access is allowed, but an answer alone stops nobody: something has to enforce it, on every path to the
application, and also when a service fails or a permission is withdrawn. Open PEP is meant to take on that part once,
with the same rules for every protocol and every way of running it.

## Core idea

1. **Check:** every call is assigned to a protected resource and action, and its token is verified. Headers sent by the
   client do not grant any rights.
2. **Decide:** a local or external decision point decides on exactly this access. Open PEP does not contain a general
   policy engine of its own.
3. **Enforce:** the call is forwarded only with a valid permission and once all preconditions are met.
4. **Record:** decision, forwarding and result are recorded separately. A permission alone does not count as proof of
   enforcement.

When in doubt, there is no access: if a required check, decision or proof is missing, the call is refused. There is no
fallback to a weaker profile.

## A framework with free choice of adapters

Open PEP follows the hexagonal architecture. The core knows neither protocols nor products; both are attached through
ports.

| Side | What is attached there | Examples |
|---|---|---|
| Driving adapters | how calls come in | HTTP/1.1 and HTTP/2, gRPC, a filter inside the application |
| Driven adapters | what Open PEP uses | identity provider, decision point, target, storage for evidence |

A composition selects adapters and connects them to the core. Several driving adapters can run side by side, and users
can add their own without changing the framework. The project itself is meant to provide:

- adapters for HTTP/1.1 and HTTP/2 over TLS, and a filter for embedding; a gRPC adapter is optional
- one adapter each for a local and for an external decision point
- three reference compositions: sidecar, standalone HTTP proxy and embedded integration
- a test kit with contract tests for adapters and compositions
- a library with which the protected application checks the security context passed on to it
- a simple store for evidence with retention periods and a log of read access

Adapter code runs in the same process and must be trusted. Whoever builds their own composition is responsible for the
selection and for proving that it meets the contract tests.

## What it is meant to do

- **Authentication:** verify signed JWT access tokens from any OAuth 2.0/OIDC provider
- **Authorisation:** evaluate roles and claims locally or ask an external decision point
- **Obligations:** enforce conditions before, during and after access, or refuse if the capability is missing
- **Validity and withdrawal:** end access when its validity ends; report access that cannot be shown to have ended
- **No bypass:** report protection as effective only once it has been shown that no unauthorised path to the target
  exists
- **HTTP safety:** reject ambiguous or contradictory messages before they reach the target
- **Multi-tenancy:** keep configuration, decisions and evidence separate for each tenant
- **Audit:** traceable evidence without tokens or secrets

Not included: sign-in, user and role management, a general policy engine, a firewall, a secret vault and the business
checks of the protected application. Open PEP cannot undo actions that have already been carried out. Scope and limits
are defined in the [requirements specification](spec/lastenheft.md).

## How it fits in

- **BLF (Business Logic Framework):** the domain-neutral foundation of the IDA projects, published by
  [Open IAM](https://github.com/ida-open/open-iam). Access decisions of the BLF are supported through a separate
  protection profile. It is optional: Open PEP is meant to work without the BLF.
- **Open IAM, [Open NET](https://github.com/ida-open/open-net) and [Open PAM](https://github.com/ida-open/open-pam):**
  not dependencies of the core.
- **Product adapters:** can be developed in separate projects against the public ports.

## Project status

- The [requirements specification](spec/lastenheft.md) has been accepted (version 1.0.0). Its
  load limits have not been measured yet.
- The [technical specification](spec/specification.md) covers the connection to the BLF and the default limits.
- The [architecture view](spec/architecture.md) describes components, ports, sequences and failure behaviour.
- The choice of a framework in hexagonal architecture is an
  [accepted architecture decision](docs/plan/adr/0001-framework-in-hexagonaler-architektur.md).
- The [roadmap](docs/plan/planning/in-progress/roadmap.md) orders the planned work; the build
  foundation is in progress.
- `make gates` checks the required tools, the documents and the integrity of the bundled rules and templates for the
  development process (`.harness/baseline/`), and builds and tests the code.

## Contributing

You need Linux on x86_64 with `bash` 4.0 or later, `git`, GNU `make`, `sha256sum`, `curl` and `tar`. The steps
below do not need Docker.

```bash
make dcheck-fetch    # fetches the documentation checker, needs network once
make build-fetch     # fetches the pinned JDK, Gradle, a-check and libraries, needs network once
make hooks-install   # activates the commit-msg hook
make gates           # runs without network
```

Every commit message must name the requirement or architecture decision it relates to, for example `LH-FA-01` from the
requirements specification; the hook checks that an identifier is present. Rules and working practice are in
[`AGENTS.md`](AGENTS.md) and [`harness/README.md`](harness/README.md); `make help` lists all targets.

Both README versions have the same content and are changed together.

## License

[MIT](LICENSE)
