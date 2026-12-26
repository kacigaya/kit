import { readFileSync } from "node:fs";
import { join } from "node:path";
import { Code } from "./code";
import * as c from "./content";
import { GitHubMark } from "./icons";
import { motionStyle } from "./motion";
import { kitVersion } from "./version";

const base = process.env.BASE_PATH;
const repo = `https://github.com/${c.site.repo}`;
const SQUIGGLE = "M0 6" + Array.from({ length: 25 }, (_, k) => `Q${k * 8 + 4} ${k % 2 ? 11 : 1} ${(k + 1) * 8} 6`).join("");
const SECTIONS: [string, string][] = [
  ["install", "Install"],
  ["theme", "Theme"],
  ["tokens", "Tokens"],
  ...c.entries.map((e): [string, string] => [e.id, e.title]),
  ["helpers", "Links and dates"],
  ["update", "Update check"],
];

function pngSize(file: string) {
  const png = readFileSync(join(process.cwd(), "public/shots", file));
  return { width: png.readUInt32BE(16), height: png.readUInt32BE(20) };
}

function Picture({ light, dark, alt, width, height, lazy, className }: { light: string; dark: string; alt: string; width: number; height: number; lazy?: boolean; className?: string }) {
  return (
    <picture className={className}>
      <source media="(prefers-color-scheme: dark)" srcSet={`${base}/${dark}`} />
      <img src={`${base}/${light}`} alt={alt} width={width} height={height} loading={lazy ? "lazy" : undefined} />
    </picture>
  );
}

function Table({ rows, code }: { rows: [string, string][]; code?: boolean }) {
  return (
    <div className="table-wrap">
      <table>
        <tbody>
          {rows.map(([name, value]) => (
            <tr key={name}>
              <th scope="row">{code ? <code>{name}</code> : name}</th>
              <td>{value}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

function Text({ text }: { text: string }) {
  return text.split("`").map((part, i) => (i % 2 ? <code key={i}>{part}</code> : part));
}

function Notes({ items }: { items: string[] }) {
  return (
    <ul className="notes">
      {items.map((n) => (
        <li key={n}>
          <Text text={n} />
        </li>
      ))}
    </ul>
  );
}

export default function Home() {
  const version = kitVersion();
  const about = {
    "@context": "https://schema.org",
    "@type": "SoftwareSourceCode",
    name: c.site.name,
    description: c.site.description,
    codeRepository: repo,
    programmingLanguage: "Kotlin",
    runtimePlatform: "Android",
    version,
    license: "https://www.gnu.org/licenses/gpl-3.0.html",
  };

  return (
    <>
      <script type="application/ld+json" dangerouslySetInnerHTML={{ __html: JSON.stringify(about).replaceAll("<", "\\u003c") }} />
      <style>{motionStyle()}</style>
      <a className="skip" href="#install">
        Skip to the documentation
      </a>

      <header className="top">
        <div className="bar">
          <a className="brand" href={`${base}/`}>
            <img src={`${base}/logo.svg`} alt="" width={40} height={40} />
            {c.site.name}
          </a>
          <a className="icon-button" href={repo} aria-label="Source code on GitHub" title="Source code on GitHub">
            <GitHubMark />
          </a>
          <a className="button small" href="#install">
            Install
          </a>
        </div>
      </header>

      <main>
        <section className="hero wide" aria-labelledby="title">
          <div className="panel">
            <div className="hero-text">
              <h1 id="title">
                {c.site.headline.before}
                <span className="mark">
                  {c.site.headline.mark}
                  <svg className="squiggle" viewBox="0 0 200 12" preserveAspectRatio="none" aria-hidden="true" focusable="false">
                    <path d={SQUIGGLE} />
                  </svg>
                </span>
                {c.site.headline.after}
              </h1>
              <p className="lead">{c.site.lead}</p>
              <div className="start">
                <p className="release">
                  <b>Version {version}</b>
                  <a href={c.central}>Maven Central</a>
                  <a href={`${repo}/releases`}>Release notes</a>
                </p>
                <Code code={c.dependency(version)} label="Gradle dependency" />
              </div>
            </div>
            <figure className="phone">
              <Picture
                light="apps/muzik-settings-light.jpg"
                dark="apps/muzik-settings-dark.jpg"
                alt="The Settings screen of Muzik, with a theme picker, a dynamic color switch, grouped rows and a floating navigation bar from kit"
                width={564}
                height={1222}
              />
            </figure>
          </div>
        </section>

        <section className="apps wide" aria-labelledby="apps-title">
          <div>
            <h2 id="apps-title">One About screen, three apps</h2>
            <p>
              kit started as the shared code of real apps. These pictures show the same component of kit 0.4.0 in each app. The colors, icons and texts come from the app.
            </p>
            <p>kit contains no texts and no icons. Your app passes them, so you can translate every word.</p>
          </div>
          <ul>
            {c.apps.map((a) => (
              <li key={a.repo}>
                <Picture
                  light={`apps/${a.file}-light.jpg`}
                  dark={`apps/${a.file}-dark.jpg`}
                  alt={`The About screen of ${a.name}`}
                  width={564}
                  height={1222}
                  lazy
                />
                <a href={`https://github.com/kacigaya/${a.repo}`}>{a.name}</a>
              </li>
            ))}
          </ul>
        </section>

        <div className="docs wide">
          <nav aria-label="Documentation">
            <ul>
              {SECTIONS.map(([id, title]) => (
                <li key={id}>
                  <a href={`#${id}`}>{title}</a>
                </li>
              ))}
            </ul>
          </nav>

          <div className="content">
            <section id="install">
              <h2>Install</h2>
              <ol className="steps">
                <li>
                  <h3>Add the dependency</h3>
                  <p>
                    In <code>app/build.gradle.kts</code>. It includes the theme and all components.
                  </p>
                  <Code code={`dependencies {\n    ${c.dependency(version)}\n}`} label="Dependency block" />
                </li>
                <li>
                  <h3>Generate your brand colors</h3>
                  <p>
                    One seed color gives light and dark schemes in three contrast levels. The script needs{" "}
                    <a href="https://docs.astral.sh/uv/">uv</a>. Run it again if the color changes, and do not edit the file.
                  </p>
                  <Code code={c.brand} label="Color generator command" lang="shell" />
                </li>
                <li>
                  <h3>Wrap your app in KitTheme</h3>
                  <p>After this step, Material 3 components use your colors and the Allo typeface too.</p>
                  <Code code={c.theme} label="KitTheme" />
                </li>
              </ol>
              <h3>Requirements</h3>
              <Table rows={c.requirements} />
              <p>Before version 1.0.0, a minor version can change the API. Use the same version for all kit modules.</p>
              <h3>With a coding agent</h3>
              <p>
                This skill teaches agents such as Claude Code and Codex to install kit and use its components.
              </p>
              <Code code={c.skill} label="Skill install command" lang="shell" />
            </section>

            <section id="theme">
              <h2>Theme</h2>
              <p>
                <code>KitTheme</code> sets the colors, the type scale and the spring motion of Material 3 Expressive.
              </p>
              <Notes items={c.themeNotes} />
              <h3>Splash screen, window and WebView</h3>
              <p>
                Compose does not control these parts. <code>setAppNightMode</code> makes them follow the theme choice in your app. Call it before{" "}
                <code>setContent</code>, and again when the user changes the theme.
              </p>
              <Code code={c.nightMode} label="setAppNightMode" />
            </section>

            <section id="tokens">
              <h2>Tokens</h2>
              <p>
                Take spacing from <code>Space</code>, colors from <code>MaterialTheme.colorScheme</code>, and text styles from{" "}
                <code>MaterialTheme.typography</code>.
              </p>
              <Table rows={c.tokens} code />
            </section>

            <section className="intro" id="components">
              <h2>Components</h2>
              <p>
                These images come from the tests of kit. The dots stand for the icons that your app passes. The code leaves out imports, and names such as{" "}
                <code>openLanguage</code> are yours.
              </p>
            </section>

            {c.entries.map((e) => (
              <section key={e.id} id={e.id} className="entry">
                <h3>{e.title}</h3>
                <p className="names">
                  {e.names.map((n) => (
                    <code key={n}>{n}</code>
                  ))}
                </p>
                <p>
                  <Text text={e.text} />
                </p>
                {e.notes && <Notes items={e.notes} />}
                <div className={e.shots.some((s) => s.tall) ? "stage tall" : "stage"}>
                  {e.shots.map((s) => (
                    <Picture key={s.file} light={`shots/${s.file}-light.png`} dark={`shots/${s.file}-dark.png`} alt={s.alt} {...pngSize(`${s.file}-light.png`)} lazy className={s.menu ? "menu" : undefined} />
                  ))}
                </div>
                <Code code={e.code} label={e.title} />
              </section>
            ))}

            <section id="helpers" className="entry">
              <h3>Links and dates</h3>
              <p>Small functions without a screen of their own.</p>
              <Table rows={c.helpers} code />
            </section>

            <section id="update">
              <h2>Update check</h2>
              <p>
                <code>kit-update</code> is a separate module for apps that publish their APK on GitHub releases. It finds a newer release, shows its notes, downloads
                the file and opens the Android installer.
              </p>
              <Code code={c.updateDependency(version)} label="Update module dependency" />
              <Notes items={c.updateNotes} />
              <div className="stage tall">
                <Picture
                  light="shots/update-sheet-available-light.png"
                  dark="shots/update-sheet-available-dark.png"
                  alt="A sheet that offers version 1.1.0 with its release notes, and the buttons Update and Later"
                  {...pngSize("update-sheet-available-light.png")}
                  lazy
                />
              </div>
              <Code code={c.updateCode} label="Update check" />
            </section>
          </div>
        </div>
      </main>

      <footer>
        <div className="wide cols">
          <p>
            kit is free software under the <a href={`${repo}/blob/main/LICENSE`}>GNU General Public License 3.0 or later</a>. The{" "}
            <a href="https://github.com/joshpuckett/allo">Allo</a> typeface by Josh Puckett is under the{" "}
            <a href={`${repo}/blob/main/licenses/Allo-OFL.txt`}>SIL Open Font License 1.1</a>.
          </p>
          <ul>
            <li>
              <a href={repo}>Source code</a>
            </li>
            <li>
              <a href={`${repo}/issues`}>Issues</a>
            </li>
            <li>
              <a href={`${repo}/releases`}>Releases</a>
            </li>
          </ul>
        </div>
      </footer>
    </>
  );
}
