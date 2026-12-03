// Runs in the Streamlit page itself (installed once by app/style.py, see decisions D-12, D-14):
// 1. marks problems in the code editor: the instant browser check (java_syntax.js) plus the
//    server's results, which the app publishes in a hidden .java-gym-problems element.
//    Marks are drawn through the Ace API, never through the editor's Streamlit arguments,
//    because changing those arguments overwrites what the user is typing.
// 2. turns off autocorrect and autocapitalisation in the simple (touch) editor's textarea.
// Scroll keeping was removed: it fought momentum scrolling on iPad (decisions D-17).
(function () {
    if (window.javaGymHelper) {
        return;
    }
    window.javaGymHelper = true;

    const LOCAL_CHECK_DELAY_MS = 400; // pause in typing before the instant check runs
    const PROBLEMS_SELECTOR = ".java-gym-problems";
    const SQUIGGLE_CLASS = "java-gym-squiggle";
    const SQUIGGLE_STYLE_ID = "java-gym-squiggle-style";
    const SQUIGGLE_CSS =
        ".ace_marker-layer .java-gym-squiggle { position: absolute;" +
        " background: url(\"data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg'" +
        " width='6' height='3'%3E%3Cpath d='M0 2.5 L1.5 0.5 L3 2.5 L4.5 0.5 L6 2.5'" +
        " fill='none' stroke='%23e51400' stroke-width='1'/%3E%3C/svg%3E\")" +
        " repeat-x left bottom; }";


    function prepareSimpleEditor() {
        // The textarea is inside the element whose class Streamlit derives from its key.
        for (const area of document.querySelectorAll('[class*="st-key-java-gym-simple-editor"] textarea')) {
            if (area.dataset.javaGymPrepared) {
                continue;
            }
            area.dataset.javaGymPrepared = "1";
            area.setAttribute("autocapitalize", "off");
            area.setAttribute("autocorrect", "off");
            area.setAttribute("autocomplete", "off");
            area.spellcheck = false;
        }
    }

    function findEditors() {
        // streamlit-ace runs in a same-origin iframe; Ace keeps its editor at element.env.editor.
        // A chapter page shows several exercises, so there may be several editors.
        const found = [];
        for (const frame of document.querySelectorAll("iframe")) {
            let doc;
            try {
                doc = frame.contentDocument;
            } catch (e) {
                continue; // not same-origin
            }
            const element = doc && doc.querySelector(".ace_editor");
            if (element && element.env && element.env.editor) {
                found.push({ doc, editor: element.env.editor });
            }
        }
        return found;
    }

    function addSquiggleStyle(doc) {
        if (!doc.head || doc.getElementById(SQUIGGLE_STYLE_ID)) {
            return;
        }
        const style = doc.createElement("style");
        style.id = SQUIGGLE_STYLE_ID;
        style.textContent = SQUIGGLE_CSS;
        doc.head.appendChild(style);
    }

    function publishedPayload() {
        // All exercises' entries together; each editor keeps those whose fingerprint matches
        // its own code, so entries never reach the wrong editor.
        const all = [];
        for (const node of document.querySelectorAll(PROBLEMS_SELECTOR)) {
            try {
                all.push(...JSON.parse(node.dataset.problems || "[]"));
            } catch (e) {
                // ignore a malformed payload
            }
        }
        return JSON.stringify(all);
    }

    function showProblems(editor) {
        const text = editor.getValue();
        const fingerprint = javaGymSyntax.fingerprint(text);
        let entries = [];
        try {
            entries = JSON.parse(publishedPayload());
        } catch (e) {
            entries = [];
        }
        // One problem per line: server results first (more precise), then the instant check.
        const byLine = new Map();
        const add = (problem) => {
            if (!byLine.has(problem.line)) {
                byLine.set(problem.line, problem.text);
            }
        };
        entries.filter((entry) => entry.fingerprint === fingerprint)
            .forEach((entry) => entry.problems.forEach(add));
        javaGymSyntax.check(text).forEach(add);

        const signature = fingerprint + JSON.stringify([...byLine]);
        if (editor.javaGymShown === signature) {
            return;
        }
        editor.javaGymShown = signature;

        const session = editor.session;
        (editor.javaGymMarkers || []).forEach((id) => session.removeMarker(id));
        editor.javaGymMarkers = [];
        const Range = editor.getSelectionRange().constructor;
        const annotations = [];
        for (const [line, message] of byLine) {
            const row = line - 1;
            if (row < 0 || row >= session.getLength()) {
                continue;
            }
            annotations.push({ row, column: 0, text: message, type: "error" });
            const rowText = session.getLine(row);
            const start = rowText.search(/\S/);
            if (start !== -1) {
                const range = new Range(row, start, row, rowText.length);
                editor.javaGymMarkers.push(session.addMarker(range, SQUIGGLE_CLASS, "text", true));
            }
        }
        session.setAnnotations(annotations);
    }

    function watchEditors() {
        const payload = publishedPayload();
        for (const found of findEditors()) {
            watchEditor(found, payload);
        }
    }

    function watchEditor({ doc, editor }, payload) {
        addSquiggleStyle(doc);
        if (!editor.javaGymWatched) {
            editor.javaGymWatched = true;
            let timer = null;
            editor.on("change", () => {
                clearTimeout(timer);
                timer = setTimeout(() => showProblems(editor), LOCAL_CHECK_DELAY_MS);
            });
        }
        if (payload !== editor.javaGymPayload) {
            editor.javaGymPayload = payload;
            showProblems(editor);
        }
    }

    setInterval(() => {
        prepareSimpleEditor();
        watchEditors();
    }, 150);
})();
