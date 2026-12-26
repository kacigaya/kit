"use client";

import { type CSSProperties, Fragment, type PointerEvent, type ReactNode, useCallback, useEffect, useId, useRef, useState } from "react";
import { LICENSES, type IconName } from "./demo-data";
import { AboutHero, AddMenu, Button, Choices, Group, Icon, IconButton, Licenses, type LicenseList, Loader, Menu, Modal, NavBar, NumberField, NumberScroll, Pages, Row, SliderRow, SplitButton, Status, ThemeRows, TopBar, useLook, Wave } from "./kit";

const KIT = "https://github.com/kacigaya/kit";
const LANGUAGES = ["English", "Français", "Deutsch"];

function useLater() {
  const timer = useRef<ReturnType<typeof setTimeout>>(undefined);
  useEffect(() => () => clearTimeout(timer.current), []);
  return useCallback((ms: number, run: () => void) => {
    clearTimeout(timer.current);
    timer.current = setTimeout(run, ms);
  }, []);
}

function Stage({ children }: { children: ReactNode }) {
  return <div className="kit t-kit k-stage">{children}</div>;
}

function Frame({ children, height = 640 }: { children: ReactNode; height?: number }) {
  return <div className="kit t-kit k-frame" style={{ height }}>{children}</div>;
}

function SettingsDemo() {
  const [language, setLanguage] = useState(0);
  const [alerts, setAlerts] = useState(true);
  const [reminders, setReminders] = useState(false);
  const [offline, setOffline] = useState(true);
  return (
    <Stage>
      <Group title="General">
        <Row title="Language" summary={LANGUAGES[language]} icon="language" onClick={() => setLanguage((language + 1) % LANGUAGES.length)} />
        <Row title="Alerts" summary="Rain and severe weather" icon="notifications_active" checked={alerts} onChecked={setAlerts} />
        <Row title="Reminders" summary={reminders ? "On" : "Off"} icon="timer" checked={reminders} onChecked={setReminders} />
        <Row title="Sync" summary="Needs an account" icon="refresh" disabled />
      </Group>
      <Group title="With icon tiles">
        <Row title="Storage" summary="12 MB" icon="download_done" tile />
        <Row title="Offline mode" summary="Watch without a connection" icon="wifi_off" tile checked={offline} onChecked={setOffline} />
      </Group>
    </Stage>
  );
}

function AppearanceDemo() {
  const { look, setLook, themed } = useLook("kit");
  const [language, setLanguage] = useState(0);
  return (
    <div className={`kit k-stage ${themed}`}>
      <ThemeRows look={look} setLook={setLook} summary="Colors from your wallpaper">
        <Row title="Language" summary={`${LANGUAGES[language]} · ${language ? "set for this app" : "follows the device"}`} icon="language" trailing={<Icon n="open_in_new" />} onClick={() => setLanguage((language + 1) % LANGUAGES.length)} />
      </ThemeRows>
    </div>
  );
}

function ChoicesDemo() {
  const [selected, setSelected] = useState(1);
  return (
    <Stage>
      <Choices label="Travel mode" choices={[["Walk", "directions_walk"], ["Bike", "directions_bike"], ["Car", "directions_car"]]} selected={selected} onSelect={setSelected} />
    </Stage>
  );
}

function InputsDemo() {
  const name = useId();
  const [quality, setQuality] = useState("High");
  const [fade, setFade] = useState(4);
  const [out, setOut] = useState(0);
  const [stop, setStop] = useState(true);
  const [minutes, setMinutes] = useState(30);
  const [progress, setProgress] = useState(0.45);
  const running = progress > 0 && progress < 1;
  useEffect(() => {
    if (!running) return;
    const t = setInterval(() => setProgress((p) => Math.min(1, p + 0.01)), 250);
    return () => clearInterval(t);
  }, [running]);
  const seconds = (v: number) => (v ? `${v} s` : "Off");
  return (
    <Stage>
      <Group title="Audio quality" radio>
        {[["Low", "64 kbps, uses the least data"], ["High", "256 kbps"], ["Lossless", "Not available on this device"]].map(([title, summary]) => (
          <Row key={title} title={title} summary={summary} radio={name} checked={quality === title} onChecked={() => setQuality(title)} disabled={title === "Lossless"} />
        ))}
      </Group>
      <Group title="Playback">
        <SliderRow title="Crossfade" value={fade} max={12} text={seconds(fade)} icon="music_note" onChange={setFade} />
        <SliderRow title="Fade out" value={out} max={12} text={seconds(out)} icon="bedtime" onChange={setOut} />
        <SliderRow title="Volume" value={60} max={100} text="60 %" icon="notifications_active" disabled />
      </Group>
      <Group title="Sleep timer">
        <Row title="Stop the music" summary={stop ? `In ${minutes} min` : "Off"} icon="timer" checked={stop} onChecked={setStop} />
        <NumberField label="Minutes" value={minutes} min={1} max={90} typeLabel="Type the minutes" error="Enter 1 to 90" onChange={setMinutes} />
      </Group>
      <Group title="Downloads">
        <Row
          title="Night drive"
          summary={running ? <Wave value={progress} label="Night drive download" /> : progress ? "42 songs, downloaded" : "42 songs"}
          icon={progress === 1 ? "download_done" : "download"}
          trailing={<IconButton n={running ? "close" : progress ? "delete" : "download"} label={running ? "Cancel the download" : progress ? "Delete the download" : "Download"} onClick={() => setProgress(progress ? 0 : 0.01)} />}
        />
        <Row title="Focus" summary="118 songs, downloaded" icon="download_done" />
      </Group>
    </Stage>
  );
}

type Playlist = { id: number; name: string; songs: number; downloaded?: boolean; shared?: boolean };
const PLAYLISTS: Playlist[] = [
  { id: 4, name: "Night drive", songs: 42, downloaded: true },
  { id: 3, name: "Focus", songs: 118, downloaded: true, shared: true },
  { id: 2, name: "Sunday kitchen", songs: 64, shared: true },
  { id: 1, name: "Running", songs: 27 },
];
const SORTS = ["Recently added", "Name", "Most songs"];

function FiltersDemo() {
  const [lists, setLists] = useState(PLAYLISTS);
  const [query, setQuery] = useState("");
  const [chips, setChips] = useState<number[]>([]);
  const [sort, setSort] = useState(0);
  const [first, setFirst] = useState(false);
  const [sorting, setSorting] = useState(false);
  const [adding, setAdding] = useState(false);
  const closeSort = useCallback(() => setSorting(false), []);
  const tests = [(p: Playlist) => !!p.downloaded, (p: Playlist) => p.songs >= 50, (p: Playlist) => !!p.shared];
  const orders = [(a: Playlist, b: Playlist) => b.id - a.id, (a: Playlist, b: Playlist) => a.name.localeCompare(b.name), (a: Playlist, b: Playlist) => b.songs - a.songs];
  const shown = lists
    .filter((p) => p.name.toLowerCase().includes(query.trim().toLowerCase()) && chips.every((c) => tests[c](p)))
    .sort((a, b) => (first ? Number(!!b.downloaded) - Number(!!a.downloaded) : 0) || orders[sort](a, b));
  const add = (name: string, songs: number) => setLists((l) => [...l, { id: l.length + 1, name: `${name} ${l.length - 3}`, songs }]);
  return (
    <Frame height={600}>
      <div className="k-page">
        <TopBar title="Playlists">
          <span className="k-anchor">
            <Button kind="text" icon="expand_more" onClick={() => setSorting(!sorting)}>{SORTS[sort]}</Button>
            <Menu
              open={sorting}
              label="Sort order"
              onClose={closeSort}
              groups={[
                SORTS.map((label, i) => ({ label, selected: sort === i, onClick: () => setSort(i) })),
                [{ label: "Downloaded first", selected: first, combines: true, onClick: () => setFirst(!first) }],
              ]}
            />
          </span>
        </TopBar>
        <div className="k-list">
          <div className="k-search">
            <Icon n="search" size={24} />
            <input type="text" enterKeyHint="search" placeholder="Search playlists" aria-label="Search playlists" value={query} onChange={(e) => setQuery(e.target.value)} />
            {query && <IconButton n="close" label="Clear search" onClick={() => setQuery("")} />}
          </div>
          <div className="k-chips" role="group" aria-label="Filters">
            {["Downloaded", "50 songs or more", "Shared"].map((label, i) => (
              <button key={label} type="button" aria-pressed={chips.includes(i)} onClick={() => setChips(chips.includes(i) ? chips.filter((c) => c !== i) : [...chips, i])}>
                <svg width={18} height={18} viewBox="0 0 24 24" aria-hidden="true" focusable="false"><path d="M5 12.5L10 17.5L19 7" /></svg>
                {label}
              </button>
            ))}
          </div>
          <span className="k-summary k-count" role="status">{shown.length} of {lists.length} playlists</span>
          {shown.length ? (
            <Group>
              {shown.map((p) => (
                <Row key={p.id} title={p.name} summary={[`${p.songs} songs`, p.downloaded && "downloaded", p.shared && "shared"].filter(Boolean).join(" · ")} icon="queue_music" />
              ))}
            </Group>
          ) : (
            <Status title="No playlist found" text="No playlist matches all filters." icon="search" action="Clear filters" onAction={() => { setChips([]); setQuery(""); }} />
          )}
        </div>
      </div>
      <AddMenu open={adding} onOpen={setAdding} label="Add" actions={[{ label: "New playlist", icon: "playlist_add", onClick: () => add("New playlist", 0) }, { label: "Import from a link", icon: "download", onClick: () => add("Imported playlist", 51) }]} />
    </Frame>
  );
}

const LIMIT = 24;

function DialogsDemo() {
  const [lists, setLists] = useState(PLAYLISTS);
  const [notes, setNotes] = useState<Record<number, string>>({});
  const [item, setItem] = useState(PLAYLISTS[0]);
  const [open, setOpen] = useState<"sheet" | "rename" | "delete" | null>("sheet");
  const [text, setText] = useState("");
  const name = text.trim();
  const tooLong = name.length > LIMIT;
  const valid = !!name && !tooLong;
  const close = () => setOpen(null);
  const note = (value: string) => {
    setNotes({ ...notes, [item.id]: value });
    close();
  };
  const rename = () => {
    if (!valid) return;
    setLists(lists.map((p) => (p.id === item.id ? { ...p, name } : p)));
    close();
  };
  const field = useId();
  return (
    <Frame>
      <div className="k-page" inert={!!open}>
        <TopBar title="Playlists" />
        <div className="k-list">
          {lists.length ? (
            <Group>
              {lists.map((p) => (
                <Row key={p.id} title={p.name} summary={[`${p.songs} songs`, notes[p.id]].filter(Boolean).join(" · ")} icon="queue_music" trailing={<Icon n="more_vert" />} onClick={() => { setItem(p); setOpen("sheet"); }} />
              ))}
            </Group>
          ) : (
            <Status title="No playlists" text="You deleted all playlists of this demo." icon="library_music" action="Bring them back" onAction={() => setLists(PLAYLISTS)} />
          )}
        </div>
      </div>
      <Modal open={open === "sheet"} kind="sheet" label={item.name} onClose={close}>
        <div className="k-sheet-head">
          <Icon n="queue_music" />
          <span><span className="k-sheet-title">{item.name}</span><span className="k-summary">{item.songs} songs</span></span>
        </div>
        <div className="k-pair">
          <Button size="medium" icon="queue_play_next" onClick={() => note("plays next")}>Play next</Button>
          <Button size="medium" kind="tonal" icon="queue_music" onClick={() => note("in the queue")}>Queue</Button>
        </div>
        <div className="k-rows">
          <Row title="Download" summary="Not available offline" icon="download" disabled />
          <Row title="Rename" icon="edit" danger={false} onClick={() => { setText(item.name); setOpen("rename"); }} />
        </div>
        <div className="k-rows">
          <Row title="Delete" icon="delete" danger onClick={() => setOpen("delete")} />
        </div>
      </Modal>
      <Modal open={open === "rename"} kind="dialog" label="Rename playlist" onClose={close}>
        <span className="k-dialog-title">Rename playlist</span>
        <div className={tooLong ? "k-field bad" : "k-field"}>
          <label htmlFor={field}>Name</label>
          <input id={field} type="text" value={text} aria-invalid={tooLong} onChange={(e) => setText(e.target.value)} onKeyDown={(e) => { if (e.key === "Enter") { e.preventDefault(); rename(); } }} />
          {text && <IconButton n="close" label="Clear" onClick={() => setText("")} />}
        </div>
        <div className={tooLong ? "k-support bad" : "k-support"}>
          <span role="status">{tooLong ? `Use ${LIMIT} characters or fewer` : ""}</span>
          <span>{name.length} / {LIMIT}</span>
        </div>
        <div className="k-buttons">
          <Button kind="text" onClick={close}>Cancel</Button>
          <Button disabled={!valid} onClick={rename}>Save</Button>
        </div>
      </Modal>
      <Modal open={open === "delete"} kind="dialog" label="Delete playlist?" onClose={close}>
        <span className="k-dialog-icon"><Icon n="delete" size={24} /></span>
        <span className="k-dialog-title center">Delete playlist?</span>
        <span className="k-body">This deletes “{item.name}”. Its songs stay in your library.</span>
        <div className="k-buttons">
          <Button kind="text" onClick={close}>Cancel</Button>
          <Button kind="error" onClick={() => { setLists(lists.filter((p) => p.id !== item.id)); close(); }}>Delete</Button>
        </div>
      </Modal>
    </Frame>
  );
}

const NAV: [string, IconName][] = [["Now", "ls_sun_cloud"], ["Radar", "ls_radar"], ["Alerts", "notifications_active"]];

function NavigationDemo() {
  const [tab, setTab] = useState(0);
  const [wide, setWide] = useState(0);
  return (
    <Stage>
      <Choices label="Window width" choices={[["Phone", "home"], ["600 dp or wider", "open_in_new"]]} selected={wide} onSelect={setWide} />
      <div className={wide ? "k-window wide" : "k-window"}>
        {wide > 0 && (
          <div className="k-rail" role="group" aria-label="Tabs">
            {NAV.map(([label, icon], i) => (
              <button key={label} type="button" aria-current={i === tab ? "page" : undefined} onClick={() => setTab(i)}><span><Icon n={icon} size={24} /></span>{label}</button>
            ))}
          </div>
        )}
        <span className="k-headline">{NAV[tab][0]}</span>
        {!wide && <NavBar tabs={NAV} selected={tab} onSelect={setTab} />}
      </div>
    </Stage>
  );
}

const ACTIONS: [string, IconName][] = [["Favorite", "favorite"], ["Add to queue", "playlist_add"], ["Download", "download"], ["Share", "ios_share"], ["Rename", "edit"], ["Delete", "delete"]];
const FITS = 4;

function SelectionDemo() {
  const [selected, setSelected] = useState([4, 2]);
  const [note, setNote] = useState("");
  const [more, setMore] = useState(false);
  const close = useCallback(() => setMore(false), []);
  const run = (label: string) => setNote(`${label}: ${selected.length} ${selected.length === 1 ? "playlist" : "playlists"}`);
  return (
    <Frame height={480}>
      <div className="k-page">
        <TopBar title={`${selected.length} selected`} subtitle={note || "Tap a playlist to select it."} />
        <div className="k-list">
          <Group>
            {PLAYLISTS.map((p) => (
              <Row key={p.id} title={p.name} summary={`${p.songs} songs`} icon="queue_music" checked={selected.includes(p.id)} onChecked={(on) => setSelected(on ? [...selected, p.id] : selected.filter((id) => id !== p.id))} />
            ))}
          </Group>
        </div>
      </div>
      {selected.length > 0 && (
        <div className="k-toolbar" role="toolbar" aria-label="Actions for the selected playlists">
          {ACTIONS.slice(0, FITS).map(([label, icon]) => <IconButton key={label} n={icon} label={label} onClick={() => run(label)} />)}
          <span className="k-anchor">
            <IconButton n="more_vert" label="More options" expanded={more} onClick={() => setMore(!more)} />
            <Menu open={more} label="More options" onClose={close} groups={[ACTIONS.slice(FITS).map(([label]) => ({ label, onClick: () => run(label) }))]} />
          </span>
        </div>
      )}
    </Frame>
  );
}

function ButtonsDemo() {
  const [note, setNote] = useState("Nothing sent yet.");
  const items = [{ label: "Schedule send", onClick: () => setNote("Scheduled for tomorrow.") }, { label: "Copy link", onClick: () => setNote("Link copied.") }];
  return (
    <Stage>
      <SplitButton kind="filled" icon="ios_share" label="Send now" onClick={() => setNote("Sent.")} more="More ways to send" items={items} />
      <SplitButton kind="tonal" icon="ios_share" label="Send now" onClick={() => setNote("Sent.")} more="More ways to send" items={items} />
      <span className="k-body k-note" role="status">{note}</span>
    </Stage>
  );
}

const TODAY = 9;
const DAYS = 31;
const FIRST = 5;

function PickersDemo() {
  const [open, setOpen] = useState<"date" | "time" | null>("date");
  const [day, setDay] = useState(14);
  const [draft, setDraft] = useState(14);
  const [time, setTime] = useState([9, 30]);
  const [clock, setClock] = useState([9, 30]);
  const [typing, setTyping] = useState(false);
  const two = (v: number) => String(v).padStart(2, "0");
  const valid = clock[0] >= 0 && clock[0] < 24 && clock[1] >= 0 && clock[1] < 60;
  const close = () => setOpen(null);
  const parts: [string, number][] = [["Hours", 23], ["Minutes", 59]];
  const change = (i: number, v: number) => setClock((c) => c.map((old, j) => (j === i ? v : old)));
  return (
    <Frame height={600}>
      <div className="k-page" inert={!!open}>
        <TopBar title="Schedule" />
        <div className="k-list">
          <Group>
            <Row title="Date" summary={`${day} January 2027`} icon="history" trailing={<Icon n="chevron_right" />} onClick={() => { setDraft(day); setOpen("date"); }} />
            <Row title="Time" summary={`${two(time[0])}:${two(time[1])}`} icon="timer" trailing={<Icon n="chevron_right" />} onClick={() => { setClock(time); setTyping(false); setOpen("time"); }} />
          </Group>
        </div>
      </div>
      <Modal open={open === "date"} kind="dialog" label="Select date" onClose={close}>
        <span className="k-summary">Select date</span>
        <span className="k-dialog-title">{draft} January 2027</span>
        <div className="k-calendar" role="group" aria-label="January 2027">
          {["M", "T", "W", "T", "F", "S", "S"].map((d, i) => <span key={i} aria-hidden="true">{d}</span>)}
          {Array.from({ length: DAYS }, (_, i) => i + 1).map((d) => (
            <button key={d} type="button" style={d === 1 ? { gridColumnStart: FIRST } : undefined} disabled={d < TODAY} className={d === TODAY ? "today" : undefined} aria-pressed={d === draft} aria-label={`${d} January 2027`} onClick={() => setDraft(d)}>{d}</button>
          ))}
        </div>
        <div className="k-buttons">
          <Button kind="text" onClick={close}>Cancel</Button>
          <Button onClick={() => { setDay(draft); close(); }}>OK</Button>
        </div>
      </Modal>
      <Modal open={open === "time"} kind="dialog" label="Choose time" onClose={close}>
        <div className="k-clock-head">
          <span className="k-dialog-title">Choose time</span>
          <IconButton n="edit" label={typing ? "Scroll the time" : "Type the time"} pressed={typing} onClick={() => { if (valid) setTyping(!typing); }} />
        </div>
        <div className="k-clock">
          {parts.map(([label, max], i) => typing
            ? <input key={label} className={clock[i] > max ? "k-number bad" : "k-number"} inputMode="numeric" aria-label={label} maxLength={2} defaultValue={two(clock[i])} onChange={(e) => change(i, /^\d+$/.test(e.target.value) ? Number(e.target.value) : -1)} />
            : <NumberScroll key={label} label={label} value={clock[i]} min={0} max={max} digits={2} onChange={(v) => change(i, v)} />)}
        </div>
        <div className="k-buttons">
          <Button kind="text" onClick={close}>Cancel</Button>
          <Button disabled={!valid} onClick={() => { setTime(clock); close(); }}>OK</Button>
        </div>
      </Modal>
    </Frame>
  );
}

function AboutDemo({ version }: { version: string }) {
  const later = useLater();
  const [state, setState] = useState<"idle" | "busy" | "done">("idle");
  const check = () => {
    setState("busy");
    later(1400, () => setState("done"));
  };
  return (
    <Frame>
      <div className="k-page">
        <TopBar title="About" />
        <div className="k-list">
          <AboutHero
            icon="kit"
            name="Kit"
            version={`Version ${version}${state === "busy" ? " · checking for updates" : state === "done" ? " · up to date" : ""}`}
            release={`${KIT}/releases/tag/v${version}`}
            busy={state === "busy"}
            menu={[{ label: "Check for updates", onClick: check }]}
          />
          <Group title="Credits">
            {([["Source code", "github.com/kacigaya/kit", "code", KIT], ["Report an issue", "github.com/kacigaya/kit/issues", "error", `${KIT}/issues`], ["Allo", "SIL Open Font License 1.1", "license", "https://github.com/joshpuckett/allo"]] as [string, string, IconName, string][]).map(([title, summary, icon, href]) => (
              <Row key={title} title={title} summary={summary} icon={icon} href={href} trailing={<Icon n="open_in_new" />} />
            ))}
          </Group>
        </div>
      </div>
    </Frame>
  );
}

const KIT_LICENSES: LicenseList = [
  { license: "Apache License 2.0", summary: "You can use, change and share it. Keep the copyright and license notices.", entries: [["Jetpack Compose and Material 3", "BOM 2026.12.00"], ["Media3", "1.11.1"], ["Room", "2.8.5"]] },
  { license: "GNU GPL 3.0", summary: "You can use, change and share it. Share your changes under the same license.", entries: [["NewPipe Extractor", "v0.27.1"]] },
  { license: "SIL Open Font License 1.1", summary: "You can use and share the font with your app. Do not sell it alone.", entries: [["Allo", "Typeface"]] },
];

const LICENSE_URLS: Record<string, string> = {
  "Apache License 2.0": "https://www.apache.org/licenses/LICENSE-2.0",
  "GNU GPL 3.0": "https://www.gnu.org/licenses/gpl-3.0.html",
  "GNU LGPL 2.1": "https://www.gnu.org/licenses/old-licenses/lgpl-2.1.html",
  "GNU GPL 2.0 with Classpath Exception": "https://openjdk.org/legal/gplv2+ce.html",
  "Mozilla Public License 2.0": "https://www.mozilla.org/MPL/2.0/",
  "BSD 3-Clause License": "https://opensource.org/license/bsd-3-clause",
  "BSD 2-Clause License": "https://opensource.org/license/bsd-2-clause",
  "MIT License": "https://opensource.org/license/mit",
  "SIL Open Font License 1.1": "https://openfontlicense.org/",
  "Creative Commons Attribution 4.0": "https://creativecommons.org/licenses/by/4.0/legalcode",
  "Etalab Open Licence 2.0": "https://www.etalab.gouv.fr/licence-ouverte-open-licence/",
};

function LicenseText({ name, license, onBack, backIcon }: { name: string; license: string; onBack: () => void; backIcon?: IconName }) {
  return (
    <>
      <TopBar title={name} subtitle={license} onBack={onBack} backIcon={backIcon} />
      <div className="k-list">
        <span className="k-body">The app shows the full text of the license here.</span>
        <Button kind="tonal" icon="open_in_new" href={LICENSE_URLS[license]}>Read it on the web</Button>
      </div>
    </>
  );
}

function LicensesDemo() {
  const [text, setText] = useState<[string, string] | null>(null);
  const pages = [{ key: "list", content: <LicensesHome onRead={(license, name) => setText([license, name])} /> }];
  if (text) pages.push({ key: "text", content: <LicenseText name={text[1]} license={text[0]} onBack={() => setText(null)} /> });
  return <Frame><Pages pages={pages} /></Frame>;
}

function LicensesHome({ onRead }: { onRead: (license: string, name: string) => void }) {
  return <Licenses groups={KIT_LICENSES} onRead={onRead} />;
}

function backCurve(x: number) {
  let lo = 0;
  let hi = 1;
  for (let i = 0; i < 20; i++) {
    const t = (lo + hi) / 2;
    if (0.3 * (1 - t) ** 2 * t + t ** 3 < x) lo = t;
    else hi = t;
  }
  return 0.3 * (1 - lo) ** 2 * lo + 3 * (1 - lo) * lo ** 2 + lo ** 3;
}

function BackDemo() {
  const later = useLater();
  const root = useRef<HTMLDivElement>(null);
  const start = useRef<{ x: number; y: number } | null>(null);
  const [page, setPage] = useState<number | null>(1);
  const [drag, setDrag] = useState({ progress: 0, side: 1, drift: 0 });
  const [phase, showPhase] = useState<"rest" | "drag" | "leave" | "cancel">("rest");
  const live = useRef({ phase, progress: 0 });
  const setPhase = (next: typeof phase) => {
    live.current.phase = next;
    showPhase(next);
  };
  const pull = phase === "rest" || phase === "cancel" ? 0 : backCurve(drag.progress);

  function down(e: PointerEvent<HTMLDivElement>) {
    if (page === null || live.current.phase !== "rest" || (e.target as Element).closest("button")) return;
    start.current = { x: e.clientX, y: e.clientY };
    e.currentTarget.setPointerCapture(e.pointerId);
  }
  function move(e: PointerEvent<HTMLDivElement>) {
    if (!start.current || !root.current) return;
    const dx = e.clientX - start.current.x;
    if (live.current.phase !== "drag" && Math.abs(dx) < 6) return;
    const { width, height } = root.current.getBoundingClientRect();
    setPhase("drag");
    live.current.progress = Math.min(1, Math.abs(dx) / width);
    setDrag({ progress: live.current.progress, side: Math.sign(dx) || 1, drift: Math.max(-1, Math.min(1, (e.clientY - start.current.y) / (height / 2))) });
  }
  function leave() {
    setPhase("leave");
    later(320, () => {
      setPage(null);
      setPhase("rest");
      root.current?.querySelector("button")?.focus({ preventScroll: true });
    });
  }
  function up(e: PointerEvent) {
    if (!start.current) return;
    start.current = null;
    if (live.current.phase !== "drag") return;
    if (e.type === "pointerup" && live.current.progress > 0.25) leave();
    else {
      setPhase("cancel");
      later(320, () => setPhase("rest"));
    }
  }

  const open = page !== null;
  return (
    <Frame height={560}>
      <div ref={root} className={`k-back ${phase}`} style={{ "--pull": open ? pull : 0, "--side": drag.side, "--drift": drag.drift } as CSSProperties}>
        <div className="k-page under" inert={open}>
          <TopBar title="Home" />
          <div className="k-list">
            <Group>
              {PLAYLISTS.map((p, i) => <Row key={p.id} title={p.name} summary={`${p.songs} songs`} icon="queue_music" trailing={<Icon n="chevron_right" />} onClick={() => setPage(i)} />)}
            </Group>
          </div>
        </div>
        {open && (
          <div className="k-page over" onPointerDown={down} onPointerMove={move} onPointerUp={up} onPointerCancel={up}>
            <TopBar title={PLAYLISTS[page].name} subtitle={`${PLAYLISTS[page].songs} songs`} onBack={leave} />
            <div className="k-list">
              <span className="k-body">Drag this page sideways, and release it to go back. A short drag brings the page back.</span>
              <span className="k-cover"><Icon n="library_music" size={48} /></span>
            </div>
          </div>
        )}
      </div>
    </Frame>
  );
}

function LoadingDemo() {
  const [loaded, setLoaded] = useState(false);
  return (
    <Stage>
      {loaded ? (
        <div className="k-loaded">
          <span className="k-tile round"><Icon n="music_note" /></span>
          <span className="k-text"><span className="k-title">Night drive</span><span className="k-summary">42 songs · updated today</span></span>
          <span className="k-cover"><Icon n="library_music" size={48} /></span>
        </div>
      ) : (
        <div className="k-loaded k-skeleton" role="progressbar" aria-label="Loading">
          <span className="k-bone round" />
          <span className="k-text"><span className="k-bone title" /><span className="k-bone summary" /></span>
          <span className="k-bone card" />
        </div>
      )}
      <Button kind="tonal" onClick={() => setLoaded(!loaded)}>{loaded ? "Load again" : "Show the content"}</Button>
      <div className="k-pane" role="progressbar" aria-label="Loading"><Loader /></div>
    </Stage>
  );
}

const PULL = 80;

function RefreshDemo() {
  const later = useLater();
  const start = useRef<number | null>(null);
  const [pull, showPull] = useState(0);
  const pulled = useRef(0);
  const setPull = (next: number) => {
    pulled.current = next;
    showPull(next);
  };
  const [refreshing, setRefreshing] = useState(false);
  const [times, setTimes] = useState(0);
  const refresh = () => {
    setRefreshing(true);
    later(1600, () => {
      setRefreshing(false);
      setTimes((t) => t + 1);
    });
  };
  const release = () => {
    if (start.current === null) return;
    start.current = null;
    if (pulled.current >= PULL) refresh();
    setPull(0);
  };
  return (
    <div>
      <div className="k-bar">
        <span className="k-sheet-title">Playlists</span>
        <IconButton n="refresh" label="Refresh" disabled={refreshing} onClick={refresh} />
      </div>
      <div
        className={start.current === null ? "k-refresh" : "k-refresh pulling"}
        style={{ "--pull": refreshing ? 1 : Math.min(1.2, pull / PULL) } as CSSProperties}
        onPointerDown={(e) => {
          if (refreshing || e.pointerType === "touch") return;
          start.current = e.clientY;
          e.currentTarget.setPointerCapture(e.pointerId);
        }}
        onPointerMove={(e) => start.current !== null && setPull(Math.max(0, (e.clientY - start.current) * 0.7))}
        onPointerUp={release}
        onPointerCancel={() => { start.current = null; setPull(0); }}
      >
        <span className="k-puller"><Loader size={38} /></span>
        <Group>
          {PLAYLISTS.slice(0, 3).map((p, i) => <Row key={p.id} title={p.name} summary={`${p.songs + (i ? 0 : times)} songs${times ? " · updated just now" : ""}`} />)}
        </Group>
      </div>
    </div>
  );
}

function StatusDemo() {
  const later = useLater();
  const [state, setState] = useState<"offline" | "busy" | "online">("offline");
  const [failed, setFailed] = useState(true);
  const online = state === "online";
  const act = () => {
    if (online) return setState("offline");
    setState("busy");
    later(1600, () => setState("online"));
  };
  return (
    <Stage>
      <Status
        title={online ? "You are back online" : "No connection"}
        text={online ? "The page can load its content now." : "Check your network, then try again."}
        icon={online ? "download_done" : "wifi_off"}
        action={online ? "Disconnect" : state === "busy" ? "Connecting" : "Retry"}
        busy={state === "busy"}
        onAction={act}
        second={online ? undefined : "Open downloads"}
        onSecond={() => later(0, () => setState("online"))}
      />
      <div>
        <div className={online ? "k-fold" : "k-fold open"} inert={online}>
          <div><div className="k-banner" role="status"><Icon n="wifi_off" size={24} /><span>You are offline. Downloaded songs still play.</span></div></div>
        </div>
        <div className={failed ? "k-fold open" : "k-fold"} inert={!failed}>
          <div>
            <div className="k-banner error">
              <Icon n="error" size={24} />
              <span><b>Playlists did not update</b>The server did not respond.</span>
              <Button onClick={() => setFailed(false)}>Try again</Button>
            </div>
          </div>
        </div>
        {!failed && <Button kind="text" onClick={() => setFailed(true)}>Show the error again</Button>}
      </div>
      <RefreshDemo />
    </Stage>
  );
}

function UpdateDemo() {
  const later = useLater();
  const [minor, setMinor] = useState(0);
  const [state, setState] = useState<"none" | "checking" | "available" | "starting" | "downloading" | "verifying" | "ready">("available");
  const [visible, setVisible] = useState(true);
  const [progress, setProgress] = useState(0);
  const next = `1.${minor + 1}.0`;
  const loading = state === "starting" || state === "downloading" || state === "verifying";
  useEffect(() => {
    if (state !== "downloading") return;
    const t = setInterval(() => setProgress((p) => Math.min(100, p + 2)), 100);
    return () => clearInterval(t);
  }, [state]);
  useEffect(() => {
    if (state !== "starting" && state !== "verifying") return;
    const t = setTimeout(() => setState(state === "starting" ? "downloading" : "ready"), 1400);
    return () => clearTimeout(t);
  }, [state]);
  if (state === "downloading" && progress === 100) setState("verifying");
  const working = state === "verifying" ? "Verifying download…" : state === "starting" ? "Downloading…" : `Downloading… ${progress}%`;
  const hide = () => setVisible(false);
  const show = () => setVisible(true);
  const update = () => {
    if (state === "available") {
      setProgress(0);
      setState("starting");
      return;
    }
    setMinor(minor + 1);
    setState("none");
    hide();
  };
  const check = () => {
    setState("checking");
    later(1400, () => {
      setState("available");
      show();
    });
  };
  const status = { none: "Last checked just now", checking: "Checking for updates", available: `Version ${next} is available`, starting: working, downloading: working, verifying: working, ready: `Version ${next} is ready` }[state];
  const trailing =
    loading ? (
      <button type="button" className="k-ring" aria-label={`${working} Show the update`} onClick={show}>
        <svg className={state === "downloading" ? undefined : "unknown"} viewBox="0 0 48 48" aria-hidden="true" focusable="false"><circle cx={24} cy={24} r={20} /><circle cx={24} cy={24} r={20} pathLength={100} strokeDasharray={`${state === "downloading" ? progress : 30} 100`} /></svg>
      </button>
    ) : state === "none" || state === "checking" ? <Button kind="tonal" size="small" icon="download" busy={state === "checking"} onClick={check}>Check</Button>
    : <Button size="small" onClick={show}>{state === "ready" ? "Install" : "Update"}</Button>;
  return (
    <Frame>
      <div className="k-page" inert={visible}>
        <TopBar title="Settings" />
        <div className="k-list">
          <Group title="About">
            <Row title={`Kit 1.${minor}.0`} summary={status} icon="kit" trailing={trailing} />
          </Group>
        </div>
      </div>
      <Modal open={visible} kind="sheet" label={`Kit ${next} is ready`} onClose={hide}>
        <div className="k-update">
          <span className={`k-update-icon ${loading ? "downloading" : state}`}><Icon n="kit" size={32} /></span>
          <span className="k-update-title">Kit {next} is ready</span>
          <span className="k-body">You have version 1.{minor}.0. The update keeps your data.</span>
          <ul>
            <li>New About links.</li>
            <li>ThemePicker follows the font size.</li>
          </ul>
          {loading && <><Wave value={state === "downloading" ? progress / 100 : null} label="Download" /><span className="k-percent">{working}</span></>}
          {loading ? <Button size="medium" kind="tonal" onClick={() => setState("available")}>Cancel download</Button> : <Button size="medium" onClick={update}>{state === "ready" ? "Install" : "Update"}</Button>}
          <Button kind="text" onClick={hide}>{loading ? "Hide, keep downloading" : "Later"}</Button>
        </div>
      </Modal>
    </Frame>
  );
}

const DEMOS: Record<string, (props: { version: string }) => ReactNode> = {
  settings: SettingsDemo,
  appearance: AppearanceDemo,
  choices: ChoicesDemo,
  inputs: InputsDemo,
  filters: FiltersDemo,
  dialogs: DialogsDemo,
  navigation: NavigationDemo,
  selection: SelectionDemo,
  buttons: ButtonsDemo,
  pickers: PickersDemo,
  about: AboutDemo,
  licenses: LicensesDemo,
  back: BackDemo,
  loading: LoadingDemo,
  status: StatusDemo,
  update: UpdateDemo,
};

export function Demo({ id, version }: { id: string; version: string }) {
  const Content = DEMOS[id];
  return <Content version={version} />;
}

type Link = [title: string, summary: string, icon: IconName, href: string, tall?: boolean];
type App = { name: string; version: string; icon: IconName; back: IconName; open: IconName; chevron: IconName; license: [string, IconName]; licenses: IconName; dynamic: string; about: string; links: Link[]; data: Link[] };

const APPS: Record<"muzik" | "light-sky" | "itivio", App> = {
  muzik: {
    name: "Muzik", version: "2.5.0", icon: "logo", back: "arrow_back", open: "open_in_new", chevron: "chevron_right", license: ["GNU GPL 3.0", "license"], licenses: "description",
    dynamic: "Use colors from your wallpaper", about: "Developer, source code, and licenses",
    links: [
      ["Source code", "github.com/kacigaya/muzik", "code", ""],
      ["Report an issue", "Bugs and ideas on GitHub", "error", "/issues"],
      ["Privacy", "What Muzik sends and stores", "info", "/blob/main/PRIVACY.md"],
    ],
    data: [],
  },
  "light-sky": {
    name: "Light Sky", version: "1.0.1", icon: "light_sky", back: "ls_arrow_back", open: "ls_open", chevron: "ls_chevron_right", license: ["GNU GPL 3.0 or later", "ls_license"], licenses: "ls_document",
    dynamic: "Colors from your wallpaper", about: "Version, credits and licenses",
    links: [["Source code", "github.com/kacigaya/light-sky", "ls_code", ""]],
    data: [
      ["Open-Meteo", "CC BY 4.0", "ls_sun_cloud", "https://open-meteo.com"],
      ["LibreWXR public server", "CC BY 4.0", "ls_radar", "https://github.com/JoshuaKimsey/LibreWXR"],
      ["MET Norway", "CC BY 4.0", "ls_rain", "https://api.met.no"],
    ],
  },
  itivio: {
    name: "itivio", version: "1.0.1", icon: "itivio", back: "arrow_back", open: "open_in_new", chevron: "chevron_right", license: ["GNU GPL 3.0 or later", "license"], licenses: "description",
    dynamic: "Colors from your wallpaper", about: "Version, credits and licenses",
    links: [["Source code", "github.com/kacigaya/itivio", "code", ""]],
    data: [
      ["Transitous", "Routes, departures, and disruptions. Transitous combines timetables from many transit agencies.", "commute", "https://transitous.org/sources/", true],
      ["OpenStreetMap", "Map data © OpenStreetMap contributors. Map tiles from OpenFreeMap, with OpenMapTiles data.", "map", "https://www.openstreetmap.org/copyright", true],
      ["MapLibre", "The map is rendered with the MapLibre Native library.", "info", "https://github.com/maplibre/maplibre-native/blob/main/LICENSE.md", true],
      ["IGN and Base Adresse Nationale", "French address search.", "location_on", "https://cartes.gouv.fr/aide/fr/guides-utilisateur/utiliser-les-services-de-la-geoplateforme/geocodage/"],
    ],
  },
};

function AboutPage({ id, avatar, onBack, onLicenses, onLicense }: { id: keyof typeof APPS; avatar: string; onBack: () => void; onLicenses: () => void; onLicense: () => void }) {
  const a = APPS[id];
  const repo = `https://github.com/kacigaya/${id}`;
  const licenses = LICENSES[id];
  const link = ([title, summary, icon, href, tall]: Link) => <Row key={title} title={title} summary={summary} icon={icon} href={href.startsWith("http") ? href : repo + href} tall={tall} trailing={<Icon n={a.open} />} />;
  return (
    <>
      <TopBar title="About" backIcon={a.back} onBack={onBack} />
      <div className="k-list">
        <AboutHero icon={a.icon} name={a.name} version={`Version ${a.version}`} release={`${repo}/releases/tag/v${a.version}`} />
        <Group title="Developer"><Row title="Gaya KACI" summary="github.com/kacigaya" avatar={avatar} href="https://github.com/kacigaya" trailing={<Icon n={a.open} />} /></Group>
        <Group title="Credits">
          {a.links.map(link)}
          <Row title={`${a.name} license`} summary={a.license[0]} icon={a.license[1]} trailing={<Icon n={a.chevron} />} onClick={onLicense} />
          <Row title="Open-source licenses" summary={<>{licenses.reduce((n, l) => n + l[2].length, 0)} components · {licenses.map((l, i) => <Fragment key={l[1]}>{i > 0 && ", "}<span className="k-unit">{l[1]}</span></Fragment>)}</>} icon={a.licenses} tall trailing={<Icon n={a.chevron} />} onClick={onLicenses} />
        </Group>
        {a.data.length > 0 && <Group title="Data">{a.data.map(link)}</Group>}
      </div>
    </>
  );
}

function MuzikRows({ onSuggestions, skips, artists }: { onSuggestions: () => void; skips: boolean; artists: boolean }) {
  const later = useLater();
  const [backup, setBackup] = useState("");
  const run = (done: string) => {
    setBackup("busy");
    later(1500, () => setBackup(done));
  };
  const busy = backup === "busy";
  return (
    <>
      <Group title="Music">
        <Row title="Suggestions" summary={[skips && "Learns from skips", artists && "Mixes in new artists"].filter(Boolean).join(" · ") || "Mixes and suggestions"} icon="queue_music" onClick={onSuggestions} />
      </Group>
      <div>
        <Group title="Your library">
          <Row title="Save backup" summary="Liked songs, playlists, follows, and play history" icon="upload" tall busy={busy} onClick={() => run("Saved the backup.")} />
          <Row title="Restore backup" summary="Merges a backup file into this library" icon="history" busy={busy} onClick={() => run("Restored the backup.")} />
        </Group>
        <div className="k-notes" role="status">
          {backup && <span>{busy ? <Loader size={16} /> : <Icon n="download_done" size={16} />}{busy ? "Working on your backup…" : backup}</span>}
          <span><Icon n="info" size={16} />A backup does not hold downloads. Restored follows download their new songs again.</span>
        </div>
      </div>
    </>
  );
}

function SettingsPage({ id, look, setLook, onAbout, onBack, children }: { id: keyof typeof APPS; look: ReturnType<typeof useLook>["look"]; setLook: ReturnType<typeof useLook>["setLook"]; onAbout: () => void; onBack?: () => void; children?: ReactNode }) {
  const later = useLater();
  const [checked, setChecked] = useState<"never" | "busy" | "done">("never");
  const a = APPS[id];
  const check = () => {
    setChecked("busy");
    later(1400, () => setChecked("done"));
  };
  return (
    <>
      <TopBar title="Settings" backIcon={a.back} onBack={onBack} />
      <div className="k-list">
        <ThemeRows look={look} setLook={setLook} summary={a.dynamic} />
        {children}
        <Group title="About">
          {id === "muzik" && (
            <Row
              title={`Muzik ${a.version}`}
              summary={{ never: "Not checked yet", busy: "Checking for updates", done: "Last checked just now" }[checked]}
              icon="music_note"
              trailing={<Button kind="tonal" size="small" icon="download" busy={checked === "busy"} onClick={check}>Check</Button>}
            />
          )}
          <Row title="About" summary={a.about} icon="info" trailing={id === "muzik" ? undefined : <Icon n={a.chevron} />} onClick={onAbout} />
        </Group>
      </div>
    </>
  );
}

const TABS: [string, IconName][] = [["Home", "home"], ["Search", "search"], ["Library", "library_music"]];

export function Phone({ id, start = [], avatar }: { id: keyof typeof APPS; start?: string[]; avatar: string }) {
  const { look, setLook, themed } = useLook(id);
  const [stack, setStack] = useState(["settings", ...start]);
  const [text, setText] = useState(["", ""]);
  const [tab, setTab] = useState(2);
  const [skips, setSkips] = useState(true);
  const [artists, setArtists] = useState(true);
  const a = APPS[id];
  const open = (page: string) => setStack((s) => [...s, page]);
  const back = () => setStack((s) => s.slice(0, -1));
  const read = (license: string, name: string) => {
    setText([name, license]);
    open("text");
  };
  const content: Record<string, () => ReactNode> = {
    settings: () => (
      <SettingsPage id={id} look={look} setLook={setLook} onAbout={() => open("about")}>
        {id === "muzik" && <MuzikRows skips={skips} artists={artists} onSuggestions={() => open("suggestions")} />}
      </SettingsPage>
    ),
    suggestions: () => (
      <>
        <TopBar title="Suggestions" onBack={back} />
        <div className="k-list">
          <Group>
            <Row title="Learn from skips" summary="A song you skip in the first 30 seconds counts against it." icon="history" tall checked={skips} onChecked={setSkips} />
            <Row title="Mix in new artists" summary="About 1 in 5 suggestions comes from an artist you haven’t played." icon="favorite" tall checked={artists} onChecked={setArtists} />
          </Group>
        </div>
      </>
    ),
    about: () => <AboutPage id={id} avatar={avatar} onBack={back} onLicenses={() => open("licenses")} onLicense={() => read("GNU GPL 3.0", `${a.name} license`)} />,
    licenses: () => <Licenses groups={LICENSES[id].map(([license, , entries]) => ({ license, entries }))} backIcon={a.back} onBack={back} onRead={read} />,
    text: () => <LicenseText name={text[0]} license={text[1]} backIcon={a.back} onBack={back} />,
  };
  const library = tab === 2;
  return (
    <div className={`kit k-phone ${themed}`} role="group" aria-label={`Interactive demo of ${a.name}`}>
      <div className={id === "muzik" ? "k-tab barred" : "k-tab"} hidden={!library}><Pages pages={stack.map((key) => ({ key, content: content[key]() }))} /></div>
      {!library && (
        <div className="k-page">
          <TopBar title={TABS[tab][0]} />
          <Status title={`${TABS[tab][0]} is not in this demo`} text="The library tab has the settings and the About screen." icon={TABS[tab][1]} action="Open the library" onAction={() => setTab(2)} />
        </div>
      )}
      {id === "muzik" && <><div className="k-fade" /><NavBar tabs={TABS} selected={tab} onSelect={setTab} /></>}
    </div>
  );
}
