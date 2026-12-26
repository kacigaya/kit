"use client";

import { type CSSProperties, type KeyboardEvent, type ReactNode, type RefObject, useEffect, useId, useRef, useState } from "react";
import { flushSync } from "react-dom";
import { ICONS, type IconName } from "./demo-data";

const EXIT_MS = 200;

export function Icon({ n, size = 20 }: { n: IconName; size?: number }) {
  const [viewBox, paths] = ICONS[n];
  return <svg className="k-icon" width={size} height={size} viewBox={viewBox} fill="currentColor" aria-hidden="true" focusable="false" dangerouslySetInnerHTML={{ __html: paths }} />;
}

function Mark({ on, size = 16 }: { on: boolean; size?: number }) {
  return (
    <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth={3} strokeLinecap="round" strokeLinejoin="round" aria-hidden="true" focusable="false">
      <path d={on ? "M5 12.5L10 17.5L19 7" : "M6.5 6.5L17.5 17.5M17.5 6.5L6.5 17.5"} />
    </svg>
  );
}

export function Group({ title, radio, children }: { title?: string; radio?: boolean; children: ReactNode }) {
  return (
    <div className="k-group" role={radio ? "radiogroup" : "group"} aria-label={title}>
      {title && <div className="k-section">{title}</div>}
      <div className="k-rows">{children}</div>
    </div>
  );
}

type RowProps = {
  title: string;
  summary?: ReactNode;
  icon?: IconName;
  tile?: boolean;
  avatar?: string;
  trailing?: ReactNode;
  tall?: boolean;
  disabled?: boolean;
  busy?: boolean;
  danger?: boolean;
  expanded?: boolean;
  href?: string;
  onClick?: () => void;
  checked?: boolean;
  onChecked?: (on: boolean) => void;
  radio?: string;
};

export function Row({ title, summary, icon, tile, avatar, trailing, tall, disabled, busy, danger, expanded, href, onClick, checked, onChecked, radio }: RowProps) {
  const className = ["k-row", tall && "tall", (disabled || busy) && "off", danger && "danger", radio && "radio", onChecked && !radio && "switch"].filter(Boolean).join(" ");
  const body = (
    <>
      {avatar && <img className="k-avatar" src={avatar} alt="" width={56} height={56} />}
      {icon && (tile ? <span className="k-tile"><Icon n={icon} /></span> : <Icon n={icon} />)}
      <span className="k-text">
        <span className={summary === undefined && danger !== undefined ? "k-label" : "k-title"}>{title}</span>
        {summary !== undefined && <span className="k-summary">{summary}</span>}
      </span>
      {trailing}
    </>
  );
  if (onChecked) {
    return (
      <label className={className}>
        <input className="k-input" type={radio ? "radio" : "checkbox"} role={radio ? undefined : "switch"} name={radio} checked={checked} disabled={disabled} onChange={(e) => onChecked(e.target.checked)} />
        {body}
        {radio ? <span className="k-radio" /> : <span className="k-switch"><span><Mark on={!!checked} /></span></span>}
      </label>
    );
  }
  if (href) return <a className={className} href={href} target="_blank" rel="noreferrer">{body}</a>;
  if (onClick || disabled) return <button type="button" className={className} onClick={busy ? undefined : onClick} disabled={disabled} aria-disabled={busy || undefined} aria-expanded={expanded}>{body}</button>;
  return <div className={className}>{body}</div>;
}

export function Choices({ label, choices, selected, onSelect }: { label: string; choices: [string, IconName][]; selected: number; onSelect: (i: number) => void }) {
  const name = useId();
  return (
    <div className="k-choices" role="radiogroup" aria-label={label}>
      {choices.map(([text, icon], i) => (
        <label key={text}>
          <input className="k-input" type="radio" name={name} checked={i === selected} onChange={() => onSelect(i)} />
          <Icon n={icon} size={18} />
          {text}
        </label>
      ))}
    </div>
  );
}

export type Look = { mode: number; dynamic: boolean };
const MODES = ["", "k-light", "k-dark"];

export function useLook(theme: string) {
  const [look, showLook] = useState<Look>({ mode: 0, dynamic: false });
  const setLook = (next: Look) => {
    if (!document.startViewTransition || matchMedia("(prefers-reduced-motion: reduce)").matches) showLook(next);
    else document.startViewTransition(() => flushSync(() => showLook(next)));
  };
  const wallpaper = theme === "muzik" ? "t-itivio" : "t-muzik";
  return { look, setLook, themed: `${look.dynamic ? wallpaper : `t-${theme}`} ${MODES[look.mode]}` };
}

export function ThemeRows({ look, setLook, summary, children }: { look: Look; setLook: (l: Look) => void; summary: string; children?: ReactNode }) {
  return (
    <Group title="Appearance">
      <div className="k-row picker">
        <span className="k-title">Theme</span>
        <Choices label="Theme" choices={[["System", "routine"], ["Light", "light_mode"], ["Dark", "dark_mode"]]} selected={look.mode} onSelect={(mode) => setLook({ ...look, mode })} />
      </div>
      <Row title="Dynamic color" summary={summary} icon="palette" checked={look.dynamic} onChecked={(dynamic) => setLook({ ...look, dynamic })} />
      {children}
    </Group>
  );
}

export function Button({ children, kind = "filled", size, icon, busy, ...rest }: { children: ReactNode; kind?: "filled" | "tonal" | "text" | "error"; size?: "small" | "medium"; icon?: IconName; busy?: boolean; onClick?: () => void; href?: string; disabled?: boolean }) {
  const waiting = busy && size === "small";
  const className = `k-button ${kind} ${size ?? ""}${waiting ? " waiting" : ""}`;
  const body = waiting ? <Loader size={32} /> : (
    <>
      {busy && <Loader size={24} />}
      {icon && <Icon n={icon} size={size === "medium" ? 24 : 18} />}
      {children}
    </>
  );
  if (rest.href) return <a className={className} href={rest.href} target="_blank" rel="noreferrer">{body}</a>;
  return <button type="button" className={className} onClick={busy ? undefined : rest.onClick} disabled={rest.disabled} aria-disabled={busy || undefined} aria-label={waiting ? "Checking for updates" : undefined}>{body}</button>;
}

export function IconButton({ n, label, onClick, disabled, expanded, pressed }: { n: IconName; label: string; onClick: () => void; disabled?: boolean; expanded?: boolean; pressed?: boolean }) {
  return (
    <button type="button" className="k-icon-button" aria-label={label} aria-disabled={disabled || undefined} aria-expanded={expanded} aria-pressed={pressed} onClick={disabled ? undefined : onClick}>
      <Icon n={n} size={24} />
    </button>
  );
}

export function Loader({ size = 48 }: { size?: number }) {
  return <span className="k-loader" style={{ width: size, height: size }} />;
}

export function Wave({ value, label }: { value: number | null; label: string }) {
  return (
    <span className={value === null ? "k-wave unknown" : "k-wave"} role="progressbar" aria-label={label} aria-valuenow={value === null ? undefined : Math.round(value * 100)} style={{ "--p": `${(value ?? 0.4) * 100}%` } as CSSProperties}>
      <span />
      <span />
    </span>
  );
}

export function SliderRow({ title, value, max, text, icon, step = 1, disabled, onChange }: { title: string; value: number; max: number; text: string; icon: IconName; step?: number; disabled?: boolean; onChange?: (v: number) => void }) {
  const part = value / max;
  return (
    <div className={disabled ? "k-row slider off" : "k-row slider"}>
      <span className="k-slider-head" aria-hidden="true">
        <span className="k-title">{title}</span>
        <span className="k-summary">{text}</span>
      </span>
      <span className={part > 0.16 ? "k-slider" : "k-slider low"} style={{ "--p": part } as CSSProperties}>
        <input type="range" min={0} max={max} step={step} value={value} disabled={disabled} aria-label={title} aria-valuetext={text} onChange={(e) => onChange?.(Number(e.target.value))} />
        <span className="k-track" />
        <Icon n={icon} size={24} />
        <span className="k-thumb"><span className="k-tip" aria-hidden="true">{text}</span></span>
      </span>
    </div>
  );
}

const ITEM = 60;

export function NumberScroll({ list, label, value, min, max, digits = 1, onChange }: { list?: RefObject<HTMLDivElement | null>; label: string; value: number; min: number; max: number; digits?: number; onChange: (v: number) => void }) {
  const own = useRef<HTMLDivElement | null>(null);
  const box = list ?? own;
  const count = max - min + 1;
  const start = useRef(value);

  useEffect(() => {
    if (box.current) box.current.scrollTop = (count + start.current - min) * ITEM;
  }, [box, count, min]);

  function scrolled() {
    const el = box.current;
    if (!el) return;
    const at = Math.round(el.scrollTop / ITEM);
    if (at < count / 2 || at >= count * 2.5) el.scrollTop += (at < count ? 1 : -1) * count * ITEM;
    const next = min + (at % count);
    if (next !== value) onChange(next);
  }

  function key(e: KeyboardEvent) {
    const by = { ArrowUp: 1, ArrowDown: -1, PageUp: 10, PageDown: -10 }[e.key];
    if (!by || !box.current) return;
    e.preventDefault();
    box.current.scrollTop += by * ITEM;
  }

  return (
    <div ref={box} className="k-number scroll" role="spinbutton" tabIndex={0} aria-label={label} aria-valuenow={value} aria-valuemin={min} aria-valuemax={max} onScroll={scrolled} onKeyDown={key}>
      {Array.from({ length: count * 3 }, (_, i) => (
        <span key={i} className={min + (i % count) === value ? "on" : undefined}>{String(min + (i % count)).padStart(digits, "0")}</span>
      ))}
    </div>
  );
}

export function NumberField({ label, value, min, max, error, typeLabel, onChange }: { label: string; value: number; min: number; max: number; error: string; typeLabel: string; onChange: (v: number) => void }) {
  const list = useRef<HTMLDivElement | null>(null);
  const [typed, setTyped] = useState<string | null>(null);
  const bad = typed !== null && !(Number(typed) >= min && Number(typed) <= max);
  const typing = typed !== null;

  return (
    <div className="k-row number">
      <span className="k-text">
        <span className="k-title">{label}</span>
        <span className="k-error" role="status">{bad ? error : ""}</span>
      </span>
      <IconButton n="edit" label={typeLabel} pressed={typing} onClick={() => setTyped(typing ? null : String(value))} />
      {typing ? (
        <input
          className={bad ? "k-number bad" : "k-number"}
          inputMode="numeric"
          autoFocus
          aria-label={label}
          aria-invalid={bad}
          maxLength={String(max).length}
          value={typed}
          onFocus={(e) => e.target.select()}
          onKeyDown={(e) => {
            if (e.key !== "Enter" || bad) return;
            e.preventDefault();
            flushSync(() => setTyped(null));
            list.current?.focus({ preventScroll: true });
          }}
          onChange={(e) => {
            const text = e.target.value.replace(/\D/g, "");
            setTyped(text);
            if (Number(text) >= min && Number(text) <= max) onChange(Number(text));
          }}
        />
      ) : (
        <NumberScroll list={list} label={label} value={value} min={min} max={max} onChange={onChange} />
      )}
    </div>
  );
}

export function Status({ title, text, icon, action, busy, onAction, second, onSecond }: { title: string; text: string; icon: IconName; action: string; busy?: boolean; onAction: () => void; second?: string; onSecond?: () => void }) {
  return (
    <div className="k-status" role="status">
      <span className="k-status-icon"><Icon n={icon} size={32} /></span>
      <span className="k-status-title">{title}</span>
      <span className="k-body">{text}</span>
      <span className="k-status-actions">
        <Button kind="tonal" busy={busy} onClick={onAction}>{action}</Button>
        {second && <Button kind="text" onClick={onSecond}>{second}</Button>}
      </span>
    </div>
  );
}

export function TopBar({ title, subtitle, back, backIcon = "arrow_back", onBack, children }: { title: string; subtitle?: string; back?: string; backIcon?: IconName; onBack?: () => void; children?: ReactNode }) {
  return (
    <div className="k-top">
      <div className="k-actions">
        {onBack && <IconButton n={backIcon} label={back ?? "Back"} onClick={onBack} />}
        <span />
        {children}
      </div>
      <div className="k-headline">{title}</div>
      {subtitle && <div className="k-subtitle" role="status">{subtitle}</div>}
    </div>
  );
}

export function NavBar({ tabs, selected, onSelect }: { tabs: [string, IconName][]; selected: number; onSelect: (i: number) => void }) {
  return (
    <div className="k-nav" role="group" aria-label="Tabs">
      {tabs.map(([label, icon], i) => (
        <button key={label} type="button" aria-label={label} aria-current={i === selected ? "page" : undefined} onClick={() => onSelect(i)}>
          <Icon n={icon} size={24} />
          <span aria-hidden="true"><span>{label}</span></span>
        </button>
      ))}
    </div>
  );
}

export function Pages({ pages }: { pages: { key: string; content: ReactNode }[] }) {
  const root = useRef<HTMLDivElement>(null);
  const last = useRef(pages.length);
  useEffect(() => {
    if (last.current === pages.length) return;
    last.current = pages.length;
    const top = root.current?.lastElementChild;
    if (top instanceof HTMLElement) top.focus({ preventScroll: true });
  }, [pages.length]);
  return (
    <div className="k-pages" ref={root}>
      {pages.map((p, i) => (
        <div key={p.key} className="k-page" tabIndex={-1} inert={i < pages.length - 1}>{p.content}</div>
      ))}
    </div>
  );
}

function usePresence(open: boolean) {
  const [shown, setShown] = useState(open);
  if (open && !shown) setShown(true);
  useEffect(() => {
    if (open) return;
    const t = setTimeout(() => setShown(false), EXIT_MS);
    return () => clearTimeout(t);
  }, [open]);
  return shown;
}

function useFocus(open: boolean, box: RefObject<HTMLDivElement | null>) {
  const openAtStart = useRef(open);
  useEffect(() => {
    if (!open) openAtStart.current = false;
    const frame = box.current?.closest(".kit");
    if (!open || !box.current || !frame) return;
    const from = document.activeElement;
    const anchor = box.current.closest(".k-anchor");
    if (!openAtStart.current) {
      const target = box.current.querySelector<HTMLElement>("input, [role=menuitemradio], [role=menuitem]") ?? box.current;
      target.focus({ preventScroll: true });
      if (target instanceof HTMLInputElement) target.select();
    }
    return () => {
      const now = document.activeElement;
      if (now && now !== document.body && !frame.contains(now)) return;
      const back = from instanceof HTMLElement && frame.contains(from) && !from.closest("[inert]") ? from : (anchor ?? frame.querySelector(".k-page:not([inert])"))?.querySelector<HTMLElement>("button");
      back?.focus({ preventScroll: true });
    };
  }, [open, box]);
}

export function Modal({ open, kind, label, onClose, children }: { open: boolean; kind: "sheet" | "dialog"; label: string; onClose: () => void; children: ReactNode }) {
  const shown = usePresence(open);
  const box = useRef<HTMLDivElement>(null);
  const kept = useRef(children);
  if (open) kept.current = children;
  useFocus(open && shown, box);
  if (!shown) return null;
  return (
    <div className={`k-modal ${kind}${open ? "" : " closing"}`} inert={!open} onKeyDown={(e) => e.key === "Escape" && onClose()}>
      <div className="k-scrim" onClick={onClose} />
      <div ref={box} className={`k-${kind}`} role="dialog" aria-label={label} tabIndex={-1}>
        {kind === "sheet" && <button type="button" className="k-handle" aria-label="Close the sheet" onClick={onClose} />}
        {kept.current}
      </div>
    </div>
  );
}

export type MenuEntry = { label: string; selected?: boolean; combines?: boolean; onClick: () => void };

export function Menu({ open, label, groups, onClose }: { open: boolean; label: string; groups: MenuEntry[][]; onClose: () => void }) {
  const shown = usePresence(open);
  const box = useRef<HTMLDivElement>(null);
  useFocus(open && shown, box);
  useEffect(() => {
    if (!open) return;
    const outside = (e: PointerEvent) => {
      if (e.target instanceof Node && !box.current?.parentElement?.contains(e.target)) onClose();
    };
    document.addEventListener("pointerdown", outside);
    return () => document.removeEventListener("pointerdown", outside);
  }, [open, onClose]);
  if (!shown) return null;

  function key(e: KeyboardEvent) {
    if (e.key === "Escape") onClose();
    const by = { ArrowDown: 1, ArrowUp: -1 }[e.key];
    if (!by || !box.current) return;
    e.preventDefault();
    const items = [...box.current.querySelectorAll<HTMLElement>("button")];
    items.at((items.indexOf(document.activeElement as HTMLElement) + by) % items.length)?.focus();
  }

  return (
    <div ref={box} className={open ? "k-menu" : "k-menu closing"} role="menu" aria-label={label} tabIndex={-1} onKeyDown={key}>
      {groups.map((group, g) => (
        <div key={g} role="group">
          {group.map((m) => (
            <button
              key={m.label}
              type="button"
              role={m.combines ? "menuitemcheckbox" : m.selected === undefined ? "menuitem" : "menuitemradio"}
              aria-checked={m.selected}
              onClick={() => {
                if (!m.combines) onClose();
                m.onClick();
              }}
            >
              {m.label}
              {m.selected && <Mark on size={20} />}
            </button>
          ))}
        </div>
      ))}
    </div>
  );
}

export function AddMenu({ open, onOpen, label, actions }: { open: boolean; onOpen: (open: boolean) => void; label: string; actions: { label: string; icon: IconName; onClick: () => void }[] }) {
  return (
    <div className={open ? "k-add open" : "k-add"} onKeyDown={(e) => e.key === "Escape" && onOpen(false)}>
      {open && <div className="k-add-outside" onClick={() => onOpen(false)} />}
      <div className="k-add-items" inert={!open}>
        {actions.map((a) => (
          <button key={a.label} type="button" onClick={() => { onOpen(false); a.onClick(); }}>
            <Icon n={a.icon} size={24} />
            {a.label}
          </button>
        ))}
      </div>
      <button type="button" className="k-fab" aria-label={label} aria-expanded={open} onClick={() => onOpen(!open)}>
        <Icon n="add" size={24} />
      </button>
    </div>
  );
}

export function SplitButton({ label, icon, kind, href, onClick, more, busy, items }: { label: string; icon: IconName; kind: "filled" | "tonal"; href?: string; onClick?: () => void; more: string; busy?: boolean; items?: MenuEntry[] }) {
  const [open, setOpen] = useState(false);
  const [close] = useState(() => () => setOpen(false));
  return (
    <div className={items ? "k-split" : "k-split single"}>
      <Button kind={kind} icon={icon} href={href} onClick={onClick}>{label}</Button>
      {items && (
        <span className="k-anchor">
          <button type="button" className={`k-button ${kind} arrow`} aria-label={more} aria-haspopup="menu" aria-expanded={open} onClick={() => setOpen(!open)}>
            {busy ? <Loader size={24} /> : <Icon n="expand_more" size={22} />}
          </button>
          <Menu open={open} label={more} groups={[items]} onClose={close} />
        </span>
      )}
    </div>
  );
}

export function AboutHero({ icon, name, version, release, busy, menu }: { icon: IconName; name: string; version: string; release: string; busy?: boolean; menu?: MenuEntry[] }) {
  return (
    <div className="k-hero">
      <button type="button" className="k-cookie" aria-label={`${name} icon`}><Icon n={icon} size={32} /></button>
      <span className="k-app">{name}</span>
      <span className="k-summary" role="status">{version}</span>
      <SplitButton kind="tonal" icon="open_in_new" label="What’s new" href={release} more="More version options" busy={busy} items={menu} />
    </div>
  );
}

export type LicenseList = { license: string; summary?: string; entries: [string, string][] }[];

export function Licenses({ groups, onBack, onRead, backIcon }: { groups: LicenseList; onBack?: () => void; onRead: (license: string, name: string) => void; backIcon?: IconName }) {
  const [query, setQuery] = useState("");
  const [open, setOpen] = useState<string[]>([]);
  const field = useRef<HTMLInputElement>(null);
  const text = query.trim().toLowerCase();
  const total = groups.reduce((n, g) => n + g.entries.length, 0);
  const found = groups
    .map((g) => ({ ...g, entries: g.license.toLowerCase().includes(text) ? g.entries : g.entries.filter(([name]) => name.toLowerCase().includes(text)) }))
    .filter((g) => g.entries.length);
  const count = found.reduce((n, g) => n + g.entries.length, 0);
  const clear = () => {
    setQuery("");
    field.current?.focus({ preventScroll: true });
  };
  return (
    <>
      <TopBar title="Licenses" subtitle={text ? `${count} of ${total} components` : `${total} open-source components`} backIcon={backIcon} onBack={onBack} />
      <div className="k-list">
        <div className="k-search">
          <Icon n="search" size={24} />
          <input ref={field} type="text" enterKeyHint="search" placeholder="Search components" aria-label="Search components" value={query} onChange={(e) => setQuery(e.target.value)} />
          {query && <IconButton n="close" label="Clear search" onClick={clear} />}
        </div>
        {!found.length && <Status title="No component found" text="Try a shorter name." icon="search" action="Clear search" onAction={clear} />}
        {found.map((g) => (
          <div key={g.license} className="k-group" role="group" aria-label={g.license}>
            <div className="k-section">{g.license} <span>{g.entries.length}</span></div>
            <div className="k-rows">
              {g.entries.map(([name, version]) => {
                const id = `${g.license}/${name}`;
                const on = open.includes(id);
                return (
                  <div key={name} className={on ? "k-license open" : "k-license"}>
                    <Row title={name} summary={version} expanded={on} onClick={() => setOpen(on ? open.filter((o) => o !== id) : [...open, id])} trailing={<span className="k-expand"><Icon n="expand_more" /></span>} />
                    <div className="k-details" inert={!on}>
                      <div>
                        {g.summary && <span className="k-body">{g.summary}</span>}
                        <Button kind="tonal" size="small" onClick={() => onRead(g.license, name)}>Read license</Button>
                      </div>
                    </div>
                  </div>
                );
              })}
            </div>
          </div>
        ))}
      </div>
    </>
  );
}
