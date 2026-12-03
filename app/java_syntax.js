// Instant checks that need no compiler, run in the browser while the user types.
// Only what can be decided reliably from the text alone: brackets, string/char literals,
// block comments. Everything else (missing ";", types, names) comes from javac on the server.
// Loaded before page_helper.js; tested with node in tests/test_java_syntax_js.py.
var javaGymSyntax = (function () {
    const CLOSING = { "(": ")", "[": "]", "{": "}" };
    const OPENING = { ")": "(", "]": "[", "}": "{" };

    // FNV-1a over UTF-16 code units; app/feedback.py computes the same value in Python.
    function fingerprint(text) {
        let hash = 0x811c9dc5;
        for (let i = 0; i < text.length; i++) {
            hash ^= text.charCodeAt(i);
            hash = Math.imul(hash, 0x01000193) >>> 0;
        }
        return hash.toString(16) + ":" + text.length;
    }

    // Returns [{line, text}] with 1-based line numbers, in the order found.
    function check(text) {
        const problems = [];
        const open = []; // unclosed brackets: {char, line}
        let line = 1;
        let i = 0;

        function skipTo(end, from) {
            // Index just past `end` (counting lines on the way), or -1 if it never comes.
            const found = text.indexOf(end, from);
            const stop = found === -1 ? text.length : found + end.length;
            for (let k = i; k < stop; k++) {
                if (text[k] === "\n") {
                    line++;
                }
            }
            return found === -1 ? -1 : stop;
        }

        function closeBracket(c) {
            const match = open.map((b) => b.char).lastIndexOf(OPENING[c]);
            if (match !== -1) {
                // e.g. "g(1;" then "}": the "(" was never closed. Report it and resynchronise.
                for (const unclosed of open.splice(match + 1)) {
                    problems.push(unclosedProblem(unclosed));
                }
                open.pop();
            } else if (open.length) {
                const top = open.pop(); // e.g. "(1 + 2]": a typo for ")"
                problems.push({
                    line,
                    text: "括号不配对：第 " + top.line + " 行的 " + top.char
                        + " 应该用 " + CLOSING[top.char] + " 关闭，这里却是 " + c,
                });
            } else {
                problems.push({ line, text: "多余的 " + c + "，前面没有对应的 " + OPENING[c] });
            }
        }

        while (i < text.length) {
            const c = text[i];
            const startLine = line;
            if (c === "\n") {
                line++;
                i++;
            } else if (text.startsWith("//", i)) {
                const end = text.indexOf("\n", i);
                i = end === -1 ? text.length : end;
            } else if (text.startsWith("/*", i)) {
                const next = skipTo("*/", i + 2);
                if (next === -1) {
                    problems.push({ line: startLine, text: "注释 /* 没有用 */ 结束" });
                    break;
                }
                i = next;
            } else if (text.startsWith('"""', i)) {
                const next = skipTo('"""', i + 3);
                if (next === -1) {
                    problems.push({ line: startLine, text: '文本块 """ 没有结束' });
                    break;
                }
                i = next;
            } else if (c === '"' || c === "'") {
                let j = i + 1;
                while (j < text.length && text[j] !== c && text[j] !== "\n") {
                    // A backslash escapes the next character, but never a line break:
                    // ordinary Java literals cannot span lines.
                    j += text[j] === "\\" && text[j + 1] !== "\n" ? 2 : 1;
                }
                if (text[j] !== c) {
                    problems.push({
                        line,
                        text: c === '"' ? '字符串缺少结尾的双引号 "' : "字符缺少结尾的单引号 '",
                    });
                }
                i = j < text.length && text[j] === c ? j + 1 : j;
            } else if (CLOSING[c]) {
                open.push({ char: c, line });
                i++;
            } else if (OPENING[c]) {
                closeBracket(c);
                i++;
            } else {
                i++;
            }
        }
        open.forEach((bracket) => problems.push(unclosedProblem(bracket)));
        return problems;
    }

    function unclosedProblem(bracket) {
        return { line: bracket.line, text: bracket.char + " 没有对应的 " + CLOSING[bracket.char] };
    }

    return { fingerprint, check };
})();
