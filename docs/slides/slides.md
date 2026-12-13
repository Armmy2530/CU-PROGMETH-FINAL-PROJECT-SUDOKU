---
theme: default
layout: cover
colorSchema: light
title: CP Sudoku Studio — Behind the Engine (Armmy)
info: |
  2110215 Programming Methodology I Final Project
  Part 2: How CP Sudoku Studio Works Under the Hood (2–3 min)
highlighter: shiki
transition: slide-left
aspectRatio: 16/9
canvasWidth: 980
fonts:
  sans: Manrope
  serif: Cormorant Garamond
  mono: JetBrains Mono
---

<div class="h-full flex flex-col items-center justify-center text-center">
  <h1 class="!text-6xl !mb-0">CP Sudoku Studio</h1>
</div>

<!--
[0:00 – 0:12 | 12 วิ]
ขอบคุณครับใหม่ ต่อจากหน้าตาและเกมเพลย์ที่ใหม่โชว์ไป ผมอาร์มมี่ครับ จะพาไปดูเบื้องหลังการทำงานของ CP Sudoku Studio ว่าเอนจินฝั่ง Logic ของเราสร้างโจทย์ ตรวจกติกา ใบ้คำตอบ และเซฟเกมยังไงให้ลื่นและแม่นยำครับ
-->

---
title: One Pure-Java Engine Powering Everything
---

<div class="cp-eyebrow">01 · How the App Connects Together</div>

# One Pure-Java Engine Powering Desktop, Demo &amp; CLI

<div class="grid grid-cols-12 gap-4 mt-2 items-stretch">
<div class="col-span-7 cp-card flex items-center justify-center !py-2">

```mermaid {scale: 0.68}
flowchart TD
    UI["JavaFX App & Board Creator<br/>HomeView · SudokuPlayView · BoardCreatorView"]
    CLI["Terminal CLI & Presenter Demo<br/>SudokuCli · DemoShowcase"]
    CORE["Pure-Java Game Engine (logic.* — 0 JavaFX)<br/>GameSession · Board · Solver · HintEngine · Storage"]

    UI -->|"moves, hints, undo"| CORE
    CLI -->|"runs same engine"| CORE
    CORE -.->|"live updates via GameStateListener"| UI

    style UI fill:#f8f3eb,stroke:#b85d3b,color:#231c17
    style CLI fill:#ede3d4,stroke:#49372b,color:#231c17
    style CORE fill:#e8efe0,stroke:#6d785b,color:#231c17
```

</div>

<div class="col-span-5 flex flex-col gap-3 justify-center">
  <div class="cp-card">
    <div class="flex items-center justify-between gap-2 mb-1.5">
      <strong class="text-sm text-[#49372b]">UI Never Freezes</strong>
      <span class="cp-pill cp-pill-warm">Background Tasks</span>
    </div>
    <p class="text-xs text-[#594a3e] leading-relaxed">
      Heavy puzzle generation and the 1-second <code>GameTimer</code> run off the JavaFX thread. <code>GameSession</code> pushes state changes through <code>GameStateListener</code>, and <code>AppShell</code> updates the screen cleanly via <code>Platform.runLater</code>.
    </p>
  </div>
  <div class="cp-card">
    <div class="flex items-center justify-between gap-2 mb-1.5">
      <strong class="text-sm text-[#49372b]">Clean Separation</strong>
      <span class="cp-pill">Zero JavaFX</span>
    </div>
    <p class="text-xs text-[#594a3e] leading-relaxed">
      Because <code>logic.*</code> has zero <code>javafx.*</code> dependencies, the exact same Sudoku rules power the desktop game, our terminal hint CLI, and fast headless JUnit tests.
    </p>
  </div>
</div>
</div>

<!--
[0:12 – 0:36 | 24 วิ]
หัวใจของโปรเจกต์คือเราแยกเอนจินเกมทั้งหมดไว้ในแพ็กเกจ logic เป็น Pure Java ล้วนๆ ไม่มี JavaFX ปนเลยครับ เวลาผู้เล่นกดเลือกด่าน กดวางเลข หรือขอคำใบ้ ฝั่ง UI จะส่งคำสั่งเข้ามาที่ GameSession ตัวเดียวกัน

ข้อดีที่เห็นชัดคือตอนสุ่มโจทย์ยากๆ หรือตอนจับเวลาด้วย GameTimer เกมจะทำงานอยู่เบื้องหลังไม่ทำให้หน้าจอกระตุก แล้วค่อยส่งอัปเดตกลับไปแสดงผลผ่าน GameStateListener แถมยังเอาเอนจินชุดนี้ไปรันโหมด CLI หรือเทสต์อัตโนมัติได้ทันทีด้วยครับ
-->

---
title: Standard & Diagonal 9x9 on One Board Engine
---

<div class="cp-eyebrow">02 · Multi-Variant Board Design</div>

# Supporting Standard &amp; Diagonal 9×9 Without Duplicating Logic

<div class="grid grid-cols-12 gap-3.5 mt-2">
<div class="col-span-6 flex flex-col gap-2.5">
  <div class="cp-card">
    <div class="flex items-center justify-between mb-1">
      <strong class="text-sm text-[#49372b]">StandardSudokuBoard</strong>
      <span class="cp-pill">27 Groups · 20 Peers</span>
    </div>
    <p class="text-xs text-[#594a3e] leading-snug">
      9 rows + 9 columns + 9 boxes (3×3). Inherits all cell storage, pencil notes, candidate calculation, and conflict checks from <code>AbstractSudokuBoard</code>.
    </p>
  </div>
  <div class="cp-card">
    <div class="flex items-center justify-between mb-1">
      <strong class="text-sm text-[#49372b]">DiagonalSudokuBoard (X-Sudoku)</strong>
      <span class="cp-pill cp-pill-warm">29 Groups · up to 32 Peers</span>
    </div>
    <p class="text-xs text-[#594a3e] leading-snug">
      Simply overrides <code>buildConstraintGroups()</code> to add both main diagonals—catching cross-box diagonal conflicts and highlighting diagonal cells automatically.
    </p>
  </div>
  <div class="cp-card !py-2.5 bg-[#f8f3eb]">
    <p class="text-xs text-[#49372b] leading-snug">
      <strong>Polymorphic Payoff:</strong> Solver, HintEngine, Board Creator, and the UI all work on <code>AbstractSudokuBoard</code>—zero <code>instanceof</code> checks needed.
    </p>
  </div>
</div>

<div class="col-span-6 cp-card flex flex-col justify-between !p-3">
  <div>
    <div class="text-xs font-bold uppercase tracking-wider text-[#b85d3b] mb-1.5">How Diagonal Extends Standard in ~6 Lines</div>

```java
public class DiagonalSudokuBoard
        extends AbstractSudokuBoard {

    @Override
    protected List<ConstraintGroup> buildConstraintGroups() {
        List<ConstraintGroup> groups =
            new ArrayList<>(buildStandardRowColBoxGroups());
        groups.add(buildMainDiagonalGroup());
        groups.add(buildAntiDiagonalGroup());
        return groups;
    }
}
```

  </div>
  <div class="mt-2 pt-2 border-t border-[#49372b]/15 text-[11.5px] text-[#594a3e]">
    Every caller just asks <code>board.getPeerPositions(pos)</code> and gets 20 or 32 peers automatically.
  </div>
</div>
</div>

<!--
[0:36 – 1:06 | 30 วิ]
ฟีเจอร์เด่นแรกของเกมคือเราเล่นได้ทั้ง Standard 9x9 และ Diagonal หรือ X-Sudoku โดยไม่ต้องเขียนเอนจินแยกสองชุดครับ

เราเอาโครงสร้างตาราง การเก็บโน้ตดินสอ และการเช็กเลขซ้ำมารวมไว้ใน AbstractSudokuBoard โดย StandardSudokuBoard มี 27 กลุ่มเงื่อนไข ส่วน DiagonalSudokuBoard แค่ override buildConstraintGroups เพิ่มเส้นทแยงมุมอีก 2 เส้นเข้าไป ทำให้ทั้ง Solver, ระบบ Hint, Board Creator และหน้าจอเกมรู้จักกติกาแนวทแยงทันทีผ่าน Polymorphism โดยไม่ต้องมี if เช็กโหมดหรือ instanceof เลยครับ
-->

---
title: Fair & Unique Puzzles — Solver & Generator
---

<div class="cp-eyebrow">03 · Puzzle Generation &amp; Validation</div>

# Guaranteeing Every Puzzle Has Exactly One Unique Solution

<div class="grid grid-cols-3 gap-3 mt-1.5">
  <div class="cp-card !py-2.5 flex flex-col">
    <span class="cp-pill self-start mb-1">Step 1 · Fill Grid</span>
    <div class="text-xs font-bold text-[#49372b] mb-1">MRV Backtracking</div>
    <p class="text-[11px] text-[#594a3e] leading-snug">
      <code>BacktrackingSolver</code> fills a complete valid 81-cell board using <strong>Minimum Remaining Values</strong> (fewest legal digits first) to prune dead ends fast.
    </p>
  </div>

  <div class="cp-card !py-2.5 flex flex-col">
    <span class="cp-pill cp-pill-warm self-start mb-1">Step 2 · Dig Holes</span>
    <div class="text-xs font-bold text-[#49372b] mb-1">Difficulty Clue Targets</div>
    <p class="text-[11px] text-[#594a3e] leading-snug">
      <code>PuzzleGenerator</code> shuffles all 81 positions and removes clues one by one until reaching the target clue count for <strong>Easy</strong>, <strong>Medium</strong>, or <strong>Hard</strong>.
    </p>
  </div>

  <div class="cp-card !py-2.5 flex flex-col">
    <span class="cp-pill self-start mb-1">Step 3 · Prove Uniqueness</span>
    <div class="text-xs font-bold text-[#49372b] mb-1">Early-Exit Check</div>
    <p class="text-[11px] text-[#594a3e] leading-snug">
      After each removal, calls <code>countSolutions(board, 2)</code>—stopping as soon as a 2nd solution appears and restoring the clue so <strong>exact 1 solution</strong> holds.
    </p>
  </div>
</div>

<!-- Difficulty Comparison: Easy vs Medium vs Hard -->
<div class="mt-2.5 cp-card !py-2.5 !px-3.5">
  <div class="flex items-center justify-between mb-1.5">
    <span class="text-[11px] font-bold uppercase tracking-wider text-[#6d785b]">Easy vs Medium vs Hard (<code>Difficulty</code> Enum · 81 Cells Total)</span>
    <span class="text-[10.5px] text-[#6e5c4f]">All presets enforce unique solution &amp; 3-mistake limit</span>
  </div>
  <div class="grid grid-cols-3 gap-2.5">
    <div class="rounded-lg bg-[#edf4e6] border border-[#6d785b]/30 px-2.5 py-1.5">
      <div class="flex items-center justify-between">
        <strong class="text-xs text-[#2f5724]">Easy</strong>
        <span class="text-[11px] font-bold text-[#2f5724]">42 clues · 39 empty</span>
      </div>
      <div class="text-[10.5px] text-[#4c5b44] mt-0.5">Generous givens; mostly Naked &amp; Hidden Singles.</div>
    </div>
    <div class="rounded-lg bg-[#f9efe2] border border-[#b85d3b]/30 px-2.5 py-1.5">
      <div class="flex items-center justify-between">
        <strong class="text-xs text-[#8f4a1f]">Medium</strong>
        <span class="text-[11px] font-bold text-[#8f4a1f]">34 clues · 47 empty</span>
      </div>
      <div class="text-[10.5px] text-[#6b4f3a] mt-0.5">Balanced givens; needs singles &amp; basic pair logic.</div>
    </div>
    <div class="rounded-lg bg-[#fae9e7] border border-[#b42d2d]/30 px-2.5 py-1.5">
      <div class="flex items-center justify-between">
        <strong class="text-xs text-[#9b2c2c]">Hard</strong>
        <span class="text-[11px] font-bold text-[#9b2c2c]">28 clues · 53 empty</span>
      </div>
      <div class="text-[10.5px] text-[#6e3b3b] mt-0.5">Sparse givens; deeper candidate elimination needed.</div>
    </div>
  </div>
</div>

<div class="mt-2.5 cp-card !py-2 !px-3.5 bg-[#f8f3eb] flex items-center justify-between gap-3">
  <div class="text-[11.5px] text-[#49372b] leading-snug">
    <strong>Reused in Board Creator:</strong> Clicking <strong>Validate</strong> runs the exact same <code>countSolutions(board, 2)</code> check before playing or exporting <code>.sudoku</code>.
  </div>
  <span class="cp-pill cp-pill-warm">Standard &amp; Diagonal</span>
</div>

<!--
[1:06 – 1:34 | 28 วิ]
ปัญหาของเกมซูโดกุคือถ้าสุ่มลบเลขมั่วๆ โจทย์อาจมีหลายคำตอบครับ เราเลยให้ BacktrackingSolver ที่ใช้ MRV เติมตารางให้เต็ม 81 ช่องก่อน แล้วค่อยๆ สุ่มลบเลขออกทีละช่องตามระดับความยากครับ — Easy เหลือ 42 ตัว, Medium เหลือ 34 ตัว และ Hard เหลือแค่ 28 ตัว

โดยทุกครั้งที่ลบออก 1 ช่อง เราจะให้ Solver ลองเช็กว่ากระดานนี้ยังแก้ได้แค่คำตอบเดียวอยู่ไหม ถ้าเริ่มมีมากกว่า 1 คำตอบก็จะใส่เลขเดิมคืนทันทีเพื่อไม่ให้โจทย์กำกวม และเรายังเอาตัวเช็กนี้ไปใช้กับปุ่ม Validate ในหน้า Board Creator ด้วยครับ
-->

---
title: Human-Like Hint Engine
---

<div class="cp-eyebrow">04 · Explainable Hint System (5-Tier Strategy Chain)</div>

# Teaching Players *Why* — Visual Guide to All 5 Hints

<div class="grid grid-cols-2 gap-2.5 mt-1.5">
  <!-- Tier 1: Naked Single -->
  <div class="cp-card !p-2.5 flex items-center gap-3">
    <div class="mini-board mini-board-3x3">
      <div class="mini-cell">1</div><div class="mini-cell">2</div><div class="mini-cell">3</div>
      <div class="mini-cell">4</div><div class="mini-cell target">5</div><div class="mini-cell">6</div>
      <div class="mini-cell">7</div><div class="mini-cell">8</div><div class="mini-cell">9</div>
    </div>
    <div class="flex-1 min-w-0">
      <div class="flex items-center gap-1.5 mb-1">
        <span class="cp-pill">Tier 1</span>
        <strong class="text-xs text-[#49372b]">Naked Single</strong>
      </div>
      <p class="text-[11px] text-[#594a3e] leading-snug">
        All other digits <code>1–4, 6–9</code> already exist in peers, leaving <strong>only 5</strong> legal in the center cell.
      </p>
    </div>
  </div>

  <!-- Tier 2: Hidden Single (Diagonal) -->
  <div class="cp-card !p-2.5 flex items-center gap-3">
    <div class="flex items-center gap-1.5 flex-shrink-0">
      <div class="flex flex-col justify-between h-[88px] py-1">
        <span class="mini-blocker">5 →</span>
        <span class="mini-blocker">5 →</span>
      </div>
      <div class="mini-board mini-board-3x3">
        <div class="mini-cell elim">×5</div><div class="mini-cell muted">·</div><div class="mini-cell muted">·</div>
        <div class="mini-cell muted">·</div><div class="mini-cell target">5</div><div class="mini-cell muted">·</div>
        <div class="mini-cell muted">·</div><div class="mini-cell muted">·</div><div class="mini-cell elim">×5</div>
      </div>
    </div>
    <div class="flex-1 min-w-0">
      <div class="flex items-center gap-1.5 mb-1">
        <span class="cp-pill">Tier 2</span>
        <strong class="text-xs text-[#49372b]">Hidden Single (Diagonal)</strong>
      </div>
      <p class="text-[11px] text-[#594a3e] leading-snug">
        <code>5</code> already exists in Rows 1 &amp; 3 outside, blocking both ends of the diagonal → <strong>only the center cell</strong> can be <code>5</code>.
      </p>
    </div>
  </div>

  <!-- Tier 3: Naked Pair -->
  <div class="cp-card !p-2.5 flex items-center gap-3">
    <div class="flex flex-col items-center gap-1 flex-shrink-0">
      <div class="text-[9px] font-bold uppercase tracking-wider text-[#6e5c4f]">Candidates in 1 Row</div>
      <div class="mini-board mini-board-row">
        <div class="mini-cell support">2, 7</div>
        <div class="mini-cell support">2, 7</div>
        <div class="mini-cell elim"><span class="line-through">2</span>, 9</div>
        <div class="mini-cell elim"><span class="line-through">7</span>, 4</div>
      </div>
      <div class="text-[9px] text-[#9b4322] font-semibold">2 cells lock {2, 7} → cut from peers</div>
    </div>
    <div class="flex-1 min-w-0">
      <div class="flex items-center gap-1.5 mb-1">
        <span class="cp-pill cp-pill-warm">Tier 3</span>
        <strong class="text-xs text-[#49372b]">Naked Pair</strong>
      </div>
      <p class="text-[11px] text-[#594a3e] leading-snug">
        Two cells can only hold <code>{2, 7}</code>, so one must be <code>2</code> and the other <code>7</code> → <strong>cut 2 &amp; 7</strong> from other cells in that row.
      </p>
    </div>
  </div>

  <!-- Tier 4: Pointing Pair -->
  <div class="cp-card !p-2.5 flex items-center gap-3">
    <div class="flex flex-col items-center gap-1 flex-shrink-0">
      <div class="text-[9px] font-bold uppercase tracking-wider text-[#6e5c4f]">Box 1 + Row 1 Candidates</div>
      <div class="mini-board mini-board-pp">
        <div class="mini-cell support">4?</div><div class="mini-cell support">4?</div><div class="mini-cell muted">·</div><div class="mini-cell elim box-sep">×4</div><div class="mini-cell elim">×4</div>
        <div class="mini-cell muted">8</div><div class="mini-cell muted">1</div><div class="mini-cell muted">9</div><div class="mini-cell muted box-sep">·</div><div class="mini-cell muted">·</div>
        <div class="mini-cell muted">3</div><div class="mini-cell muted">6</div><div class="mini-cell muted">2</div><div class="mini-cell muted box-sep">·</div><div class="mini-cell muted">·</div>
      </div>
    </div>
    <div class="flex-1 min-w-0">
      <div class="flex items-center gap-1.5 mb-1">
        <span class="cp-pill cp-pill-warm">Tier 4</span>
        <strong class="text-xs text-[#49372b]">Pointing Pair (Box-Line)</strong>
      </div>
      <p class="text-[11px] text-[#594a3e] leading-snug">
        In Box 1, candidate <code>4?</code> only fits on Row 1 → <strong>eliminate 4</strong> (<code>×4</code>) from the rest of Row 1 outside Box 1.
      </p>
    </div>
  </div>
</div>

<!-- Tier 5: Solver Fallback -->
<div class="mt-2.5 cp-card !py-2 !px-3.5 bg-[#f8f3eb] flex items-center justify-between gap-3">
  <div class="flex items-center gap-2.5">
    <span class="cp-pill">Tier 5 · Fallback</span>
    <span class="text-xs text-[#49372b]">
      <strong>Solver Deduction:</strong> If Tiers 1–4 find no direct rule, <code>BacktrackingSolver</code> picks the most constrained cell (e.g. <code>{3,8}</code> → <strong class="text-[#2f5724]">8</strong>) so Hint never gets stuck.
    </span>
  </div>
  <span class="cp-pill cp-pill-warm">Strategy Pattern</span>
</div>

<!--
[1:34 – 2:02 | 28 วิ]
อีกจุดที่เราตั้งใจทำมากคือระบบ Hint ครับ แทนที่จะเฉลยเลขแบบสุ่ม เราอยากให้ผู้เล่นเข้าใจเหตุผลเหมือนมีคนสอนเล่น

HintEngine จะรันกลยุทธ์จากง่ายไปยาก 5 ระดับตามภาพเลยครับ:
1. Naked Single ช่องที่เหลือเลขเดียวที่ใส่ได้
2. Hidden Single เช่นบนแนวทแยงที่เลข 5 วางได้แค่ช่องเดียว
3. Naked Pair จับคู่ 2 ช่องที่มีตัวเลือกเหมือนกัน แล้วตัดเลขคู่นั้นออกจากช่องอื่นในแถว
4. Pointing Pair เมื่อเลขในกล่อง 3x3 อยู่ได้แค่แถวเดียว ก็ตัดเลขนั้นออกนอกกล่องได้
และ 5. Solver Fallback เป็นแผนสำรองที่ใช้ BacktrackingSolver เฉลยช่องที่เหลือตัวเลือกน้อยที่สุด ทำให้ปุ่ม Hint ใช้ได้เสมอไม่ตันครับ
-->

---
title: Undo/Redo, Autosave & Automated Quality
---

<div class="cp-eyebrow">05 · Rock-Solid Play &amp; Verification</div>

# Reversible Moves, Seamless Resume &amp; 66 Automated Tests

<div class="grid grid-cols-12 gap-3.5 mt-2">
  <div class="col-span-6 flex flex-col gap-2.5">
    <div class="cp-card !py-2.5">
      <div class="flex items-center justify-between gap-2 mb-1">
        <strong class="text-xs text-[#49372b]">Exact Undo / Redo Stack</strong>
        <span class="cp-pill">Command Pattern</span>
      </div>
      <p class="text-[11.5px] text-[#594a3e] leading-snug">
        <code>SetValue</code>, <code>ToggleNote</code>, <code>Erase</code>, and <code>ApplyHint</code> extend <code>AbstractCellCommand</code> (<code>GameCommand</code>), snapshotting both digit &amp; pencil marks so <code>CommandHistory</code> restores every move cleanly.
      </p>
    </div>
    <div class="cp-card !py-2.5">
      <div class="flex items-center justify-between gap-2 mb-1">
        <strong class="text-xs text-[#49372b]">Autosave &amp; <code>.sudoku</code> Files</strong>
        <span class="cp-pill cp-pill-warm">GameStorage</span>
      </div>
      <p class="text-[11.5px] text-[#594a3e] leading-snug">
        Every move persists an immutable <code>GameSnapshot</code> (clues, entries, notes, timer, mistakes) via <code>FileGameStorage</code> for instant <strong>Continue Saved</strong>, rejecting corrupt files safely.
      </p>
    </div>
    <div class="cp-card !py-2.5">
      <div class="flex items-center justify-between gap-2 mb-1">
        <strong class="text-xs text-[#49372b]">Live Theme Broadcast</strong>
        <span class="cp-pill">ThemeListener</span>
      </div>
      <p class="text-[11.5px] text-[#594a3e] leading-snug">
        <code>ThemeManager</code> broadcasts immutable <code>ThemePalette</code> updates to every UI view &amp; cell at once; Checkstyle enforces <code>private</code> fields everywhere.
      </p>
    </div>
  </div>

  <div class="col-span-6 flex flex-col gap-2.5">
    <div class="cp-card !py-2.5">
      <div class="grid grid-cols-3 gap-2 text-center">
        <div>
          <div class="cp-stat">66</div>
          <div class="text-[11px] text-[#594a3e]">JUnit 5 Tests (23 Suites)</div>
        </div>
        <div>
          <div class="cp-stat">0</div>
          <div class="text-[11px] text-[#594a3e]">Checkstyle Errors</div>
        </div>
        <div>
          <div class="cp-stat">0</div>
          <div class="text-[11px] text-[#594a3e]">Javadoc Warnings</div>
        </div>
      </div>
    </div>
    <div class="cp-card !p-3 flex-1 flex flex-col justify-between">
      <div>
        <div class="text-xs font-bold uppercase tracking-wider text-[#6d785b] mb-1.5">What Our Tests &amp; CI Verify</div>
        <ul class="text-[11.5px] text-[#594a3e] space-y-1 list-disc pl-4 leading-snug">
          <li>Diagonal cross-box conflicts &amp; fixed-clue protection</li>
          <li>Unique-solution generation &amp; all 5 hint strategy fixtures</li>
          <li>Exact undo of values/notes &amp; corrupt <code>.sudoku</code> rejection</li>
          <li>Zero-JavaFX rule in <code>logic.*</code> + ClassLoader WAV audio headers</li>
        </ul>
      </div>
      <div class="mt-2 pt-2 border-t border-[#49372b]/15 text-[11px] text-[#49372b]">
        <strong>CI Releases:</strong> Smoke-tested standalone JARs for Linux, Windows &amp; macOS from an empty folder.
      </div>
    </div>
  </div>
</div>

<!--
[2:02 – 2:32 | 30 วิ]
ส่วนรายละเอียดระหว่างเล่น ทุกการวางเลข จดโน้ต ลบ หรือกด Apply Hint จะถูกห่อเป็น Command ผ่าน AbstractCellCommand เก็บสถานะก่อนหน้าไว้ ทำให้ Undo และ Redo คืนค่าได้แม้กระทั่งโน้ตดินสอเดิมครับ พร้อมระบบ FileGameStorage ที่ autosave เกมอัตโนมัติทุกตา และรองรับการ import/export ไฟล์ .sudoku

ทั้งหมดนี้เราคุมคุณภาพด้วย JUnit 5 จำนวน 66 เทสต์ ครอบคลุมตั้งแต่กติกาแนวทแยง คำตอบเดียว เคส Hint ทั้ง 5 แบบ ไปจนถึงดักไฟล์เซฟเสีย พร้อม CI ที่ตรวจ Checkstyle 0 error, Javadoc 0 warning และทดสอบรันไฟล์ JAR จากโฟลเดอร์เปล่าครบทั้ง 3 ระบบปฏิบัติการครับ
-->

---
layout: end
title: Thank You
---

<div class="h-full flex flex-col items-center justify-center text-center">
  <h1 class="!text-6xl !mb-0">Thank You!</h1>
</div>

<!--
[2:32 – 2:36 | 4 วิ]
ขอบคุณที่รับชมครับ!
-->
