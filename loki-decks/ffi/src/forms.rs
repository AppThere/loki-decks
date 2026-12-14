//! `loki.formValues`: what the selection has now, in the shape the setting commands take, so a command's form can
//! start with them (the kit's `formDefaults`). DeckCraft's own readers answer for the whole slide (`slide.inspect`)
//! or for the text (`format.state`); this picks the first selected object and the current slide, and words each value
//! as its command's parameter is written: sizes and positions in points, angles in degrees, spacing in lines or
//! points.

use deckcraft_engine::{Session, Target};
use serde_json::{Map, Value, json};

/// The selection's and the current slide's values, or `{}` with no presentation open. Only reads: the two engine
/// commands it asks are queries, which neither change the presentation nor go in the macro journal.
pub(crate) fn values(session: &mut Session) -> Value {
    let Some(st) = session.active() else { return json!({}) };
    let mut v = Map::new();
    if st.selection.target == Target::Slides
        && let Some(slide) = st.current_slide()
    {
        v.insert("slideName".into(), json!(slide.name));
    }
    let first = st.selection.shapes.first().and_then(|id| st.shape(*id)).map(|sh| (sh.id, sh.name.clone(), sh.descr.clone(), sh.decorative));
    let editing = st.selection.text.is_some();
    if let Some((id, name, descr, decorative)) = &first {
        v.insert("shapeName".into(), json!(name));
        v.insert("altText".into(), json!(descr));
        v.insert("decorative".into(), json!(decorative));
        // The box as drawn: a placeholder's comes from its layout until it is moved.
        if let Ok(slide) = session.execute("slide.inspect", &json!({}))
            && let Some(shape) = slide["shapes"].as_array().and_then(|all| all.iter().find(|s| s["id"] == json!(id)))
            && let Some([x, y, w, h]) = shape["box"].as_array().and_then(|b| <&[Value; 4]>::try_from(b.as_slice()).ok())
        {
            v.insert("x".into(), x.clone());
            v.insert("y".into(), y.clone());
            v.insert("width".into(), w.clone());
            v.insert("height".into(), h.clone());
            v.insert("rotation".into(), shape["rotation"].clone());
        }
    }
    if (first.is_some() || editing)
        && let Ok(text) = session.execute("format.state", &json!({}))
    {
        v.insert("font".into(), text["font"].clone());
        v.insert("size".into(), text["size"].clone());
        // `format.lineSpacing` takes a multiple of single spacing as `lines`, or exact spacing as `pt`.
        let spacing = &text["lineSpacing"];
        let key = match spacing["kind"].as_str() {
            Some("pct") => Some("lines"),
            Some("pts") => Some("pt"),
            _ => None,
        };
        if let Some(key) = key {
            v.insert("lineSpacing".into(), json!({key: spacing["v"]}));
        }
    }
    Value::Object(v)
}
