//! What is DeckCraft's own: the session, how methods reach it, and the slide renderer.

use deckcraft_engine::render::{RenderOpts, render_slide};
use deckcraft_engine::{Target, UiRequest};
use deckcraft_mcp::{Backend, Headless};
use serde_json::{Value, json};

use crate::Rendered;
use crate::forms;
use crate::publish::{self, Held};

pub(crate) struct Inner {
    h: Headless,
    /// What commands asked of the front end since it last read them, each with the command that asked.
    requests: Vec<Value>,
    /// A save on its way to the user's file (`loki.holdUnsaved`).
    held: Held,
}

/// A session holding a new presentation.
pub(crate) fn new() -> Inner {
    Inner { h: Headless::with_document(), requests: Vec::new(), held: Held::default() }
}

/// Every control-protocol method the headless backend answers (`engine.execute`, `engine.commands`,
/// `document.inspect`, `ui.pointer`, `ui.key`, `ui.text`, `ui.tool.select`, …), and what the kit's saving asks:
/// `loki.holdUnsaved` and `loki.confirmSaved` (see [`publish`]); and `loki.formValues`, what a command's form starts
/// with (see [`forms`]).
///
/// `engine.execute` of an engine command runs it as the desktop front end does, so what it asks of the window (a
/// file picker, a dialog, a pane, a message) is kept for [`ui_requests`] instead of being dropped, as the headless
/// backend does for callers with no window. Anything else, a desktop-only id included, goes through the headless
/// backend, which says why it can't run.
pub(crate) fn call(inner: &mut Inner, method: &str, params: Value) -> Result<Value, String> {
    let id = params.get("command").and_then(Value::as_str).map(str::to_string);
    match (method, id) {
        ("engine.execute", Some(id)) if id == "loki.formValues" => Ok(forms::values(&mut inner.h.session)),
        ("engine.execute", Some(id)) if deckcraft_engine::find_command(&id).is_some() => {
            let p = params.get("params").cloned().filter(|v| !v.is_null()).unwrap_or_else(|| json!({}));
            if !p.is_object() {
                return Err(format!("engine.execute: `params` of `{id}` must be an object"));
            }
            let result = inner.h.session.execute(&id, &p).map_err(|e| e.to_string());
            let asked = std::mem::take(&mut inner.h.session.ui_requests);
            inner.requests.extend(asked.into_iter().map(|q| request_json(&id, q)));
            result
        }
        ("loki.holdUnsaved", _) => Ok(publish::hold(&mut inner.held, &mut inner.h.session)),
        ("loki.confirmSaved", _) => Ok(publish::confirm(&mut inner.held, &mut inner.h.session, &params)),
        _ => inner.h.call(method, params),
    }
}

/// One request as the front end reads it: what to show, and the command that asked for it, so a picker's answer
/// can go back to that command.
fn request_json(command: &str, q: UiRequest) -> Value {
    match q {
        UiRequest::Dialog { id, params } => json!({"dialog": id, "params": params, "command": command}),
        UiRequest::Pane { id } => json!({"pane": id, "command": command}),
        UiRequest::StartShow { from } => json!({"startShow": from, "command": command}),
        UiRequest::Message { text } => json!({"message": text, "command": command}),
        UiRequest::PickFile { purpose } => json!({"pickFile": purpose, "command": command}),
        UiRequest::Media { action, shape, ms } => json!({"media": action, "shape": shape, "ms": ms, "command": command}),
    }
}

/// What commands asked the front end to do since the last call, oldest first; reading them clears them.
/// `{"dialog": id, "params": {…}, "command": id}`, `{"pane": id, …}`, `{"startShow": slide, …}`,
/// `{"message": text, …}`, `{"pickFile": purpose, …}` or `{"media": action, "shape": id, "ms": n|null, …}`.
pub(crate) fn ui_requests(inner: &mut Inner) -> Value {
    Value::Array(std::mem::take(&mut inner.requests))
}

/// Which toggles are on, by command id: what the desktop ribbon reads (`format.state` at the selection, the
/// master view being edited, the format painter).
pub(crate) fn on(inner: &mut Inner) -> Vec<&'static str> {
    let mut on = Vec::new();
    let s = &inner.h.session;
    if s.painter.is_some() {
        on.push("format.painter");
    }
    let Some(d) = s.active() else { return on };
    match d.selection.target {
        Target::Slides => {}
        Target::Master { .. } | Target::Layout { .. } => on.push("view.slideMaster"),
        Target::Handout => on.push("view.handoutMaster"),
        Target::NotesMaster => on.push("view.notesMaster"),
    }
    // As the ribbon: with nothing selected there is no formatting to show.
    if d.selection.shapes.is_empty() && d.selection.text.is_none() {
        return on;
    }
    let s = &mut inner.h.session;
    let st = s.execute("format.state", &json!({})).unwrap_or_default();
    let flag = |k: &str| st.get(k).and_then(Value::as_bool).unwrap_or(false);
    for (id, key) in [
        ("format.bold", "bold"),
        ("format.italic", "italic"),
        ("format.underline", "underline"),
        ("format.strikethrough", "strike"),
        ("format.superscript", "superscript"),
        ("format.subscript", "subscript"),
        ("format.bullets", "bullets"),
        ("format.numbering", "numbering"),
    ] {
        if flag(key) {
            on.push(id);
        }
    }
    let align = st.get("align").and_then(Value::as_str).unwrap_or("");
    for (id, a) in [("format.alignLeft", "l"), ("format.alignCenter", "ctr"), ("format.alignRight", "r"), ("format.justify", "just")] {
        if align == a {
            on.push(id);
        }
    }
    on
}

/// Every command [`on`] can name: a button for one shows whether it is on, off as well as on.
pub(crate) const TOGGLES: &[&str] = &[
    "format.painter",
    "view.slideMaster",
    "view.handoutMaster",
    "view.notesMaster",
    "format.bold",
    "format.italic",
    "format.underline",
    "format.strikethrough",
    "format.superscript",
    "format.subscript",
    "format.bullets",
    "format.numbering",
    "format.alignLeft",
    "format.alignCenter",
    "format.alignRight",
    "format.justify",
];

pub(crate) fn surface(inner: &mut Inner) -> Value {
    let Some(st) = inner.h.session.active() else { return json!({"kind": "slides", "pages": 0, "current": 0}) };
    json!({"kind": "slides", "pages": st.doc.slides.len(), "current": st.selection.slide})
}

/// Slide `page` as the editor shows it (placeholder prompts and outlines), at `scale` pixels per point.
pub(crate) fn render(inner: &mut Inner, page: u32, scale: f32, max_pixels: u64) -> Option<Rendered> {
    let st = inner.h.session.active()?;
    let i = usize::try_from(page).ok()?;
    if i >= st.doc.slides.len() {
        return None;
    }
    let (w, h) = (st.doc.slide_size.width, st.doc.slide_size.height);
    let px = (w * f64::from(scale)).ceil() * (h * f64::from(scale)).ceil();
    if !px.is_finite() || px > max_pixels as f64 {
        return None;
    }
    let img = render_slide(&st.doc, i, &RenderOpts { scale: f64::from(scale), edit: true, ..Default::default() });
    Some(Rendered { width: img.width, height: img.height, pages: u32::try_from(st.doc.slides.len()).unwrap_or(u32::MAX), rgba: img.to_straight() })
}
