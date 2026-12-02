---
status: todo
priority: P2
complexity: 5
readiness: 0%
agent:
---

# T6. LAN, physical devices and pairing

Agents on physical devices and other machines connect over the local network, so they need discovery, pairing, authentication and encryption. This task adds them, together with the agents that depend on them.

Scope (`research.md` §3.5, §7, phase 5, and Q5, Q8):

- mDNS discovery of agents.
- Pairing by QR code or six-digit code with SPAKE2 bound to TLS, then mutual TLS with pinned certificates, and revocation of a paired agent.
- Physical Android devices over Wi-Fi.
- Physical iOS devices through `devicectl`. A durable agent needs a paid Apple Developer team.
- A remote desktop agent with an installer and auto-update.
- Desktop mode with a real OS window on the agent, behind an opt-in, because it needs the OS screen-capture consent.
- Test runs on a remote agent.

Done when a phone is paired by QR code, streams a story and runs tests on the device, and a port scan of the agent finds no port that answers without authentication.

Needs T5.

Check: pair, stream and run tests on a physical phone; port-scan the agent before and after pairing; revoke the agent and see the next connection refused.
