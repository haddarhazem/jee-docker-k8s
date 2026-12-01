# Product

<!-- impeccable:product-schema 1 -->

## Platform

web

## Users

- **Primary:** a software-architecture student presenting the course project "Conteneurisation d'application JEE avec Docker et Kubernetes" at an oral defense (soutenance).
- **Audience:** the professor and classmates, watching the app projected on a large screen while the student narrates live. Text and state changes must be readable from the back of a room.

## Product Purpose

A small Jakarta EE application ("Gestion des étudiants", CRUD on students) whose real purpose is to make Docker and Kubernetes visible. Success means the audience understands, by watching, four things:

1. Load balancing: every request lands on one of several pods.
2. Self-healing and scaling: pods die, are recreated, start up and become ready.
3. Zero-downtime rolling update: v1 (blue) is replaced by v2 (green) with no failed request, and can be rolled back.
4. Architecture and persistence: Nginx Ingress → Service → WildFly pods → PostgreSQL with a persistent volume; data survives the database pod's deletion.

## Positioning

The app observes and drives its own cluster: the dashboard is served by the very pods it shows, and each request shows which pod answered it. It is a teaching instrument, not a generic monitoring tool.

## Operating Context

- Runs locally on a kind cluster (1 control-plane + 2 workers) on Docker Desktop, Windows 10; also runs with Docker Compose (no Kubernetes API there).
- The student triggers demos either from buttons in the dashboard or from PowerShell scripts (`scripts/demo-*.ps1`).
- Three servers: Nginx Ingress, WildFly 42 (Jakarta EE 10), PostgreSQL 16.

## Capabilities and Constraints

- Plain JSP + vanilla JS + CSS, served by WildFly; no front-end build step, no external CDN dependency during the demo.
- Dashboard actions (scale, delete a pod, deploy v1/v2, delete the database pod) go through the Kubernetes API with a ServiceAccount limited to the `jee-demo` namespace (plus read-only node listing). Demo-only; must be disableable by configuration.
- UI language: French.
- Versions are distinguished by image tag: `jee-app:1.0` (blue accent) and `jee-app:2.0` (green accent).

## Evidence on Hand

- Measured results from tests: rolling update and rollback with 0 failed requests out of 52; pod recreated in about 11 s; 5 pods ready in about 20 s; 6 students before and after deleting `postgres-0`.
- Sample data: five fictional students seeded by `init.sql`. No real people or institutions.

## Product Principles

1. Every visual state maps to a real Kubernetes state; nothing is simulated.
2. Readable from across a room: the presenter narrates, the screen proves.
3. One click, one concept: each control demonstrates exactly one Kubernetes idea.
4. Failures are shown honestly (failed requests count in red), because zero is only convincing if errors would be visible.
