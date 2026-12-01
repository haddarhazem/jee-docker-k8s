---
version: 1
slug: "app-src-main-webapp-web-inf-views-cluster-jsp"
primary_target: "app/src/main/webapp/WEB-INF/views/cluster.jsp"
related_targets: ["app/src/main/webapp/WEB-INF/views/list.jsp","app/src/main/webapp/WEB-INF/views/form.jsp"]
---

# Surface: tableau de bord du cluster (/cluster) et pages Étudiants

Mode: Operate. Projected in a lit classroom while the student narrates; one 1440x900 or 1920x1080 viewport, no scrolling.
Job: make load balancing, self-healing/scaling, zero-downtime rolling update and persistence visible; trigger each demo with one click.
Constraints: JSP + vanilla JS + CSS, self-hosted fonts, no CDN at demo time; every state comes from the Kubernetes API or real /info responses.

## Direction contract

THESIS: The cluster as a hand-hung stadium scoreboard: each pod is a team plate whose tally of served requests is readable from the back row. Refuses the dark navy KPI-tile dashboard with status dots.

OWN-WORLD: Painted slate frame (#22303a) owning header and node columns; white enamel plates (#fbfbf8) with black Barlow Condensed tabular numerals; Barlow for text. Version colours do real work: blue #2563eb v1, green #15803d v2; red #d92d20 only for failures; scoreboard yellow #f5c400 only on pressable controls. Flat, no bevels, no stadium lights.

STORY: The audience sees requests land on plates, a deleted plate get replaced, plates turn green one by one with zero red bars, and the database plate vanish while its volume and student count stay.

FIRST VIEWPORT: Slate header: product name, head rule (namespace, deployment, révision, image), tabs Cluster/Étudiants. Left ~75%: request path strip; one slate column per worker node with pod plates (jersey code, huge tally, state line, version band); database plate with its volume; 120-bar request barcode across the bottom. Right ~25%: traffic numbers, yellow demo controls with the equivalent kubectl command, Kubernetes event feed.

FORM: candidate 6 of 7 (stadium scoreboard); seed:bccedcb528fb5def. Raises kept: action-only yellow (warm app), one viewport (vertical feed), hairline request barcode (datamatics), one jersey code per pod (catalog sleeve), head rule naming what is in view (lexicon). Signature move: tally numerals rolling up on the plate that served each request.

FINISH: unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, DESIGN.md, and every shipping raster carrying its provenance
