//! A save that isn't done until a copy reaches the user's file. On Android and iOS the engine writes a copy in the
//! app's storage and calls the presentation saved; the front end then copies that to the file the user picked, which
//! can fail. `loki.holdUnsaved`, straight after the engine's save, puts the presentation back to unsaved (so closing
//! asks), and `loki.confirmSaved` takes that back once the user's file holds it. The kit's `saveToUsersFile` calls
//! both, and reads `file.info`, which DeckCraft has.

use std::sync::Arc;

use deckcraft_engine::Session;
use deckcraft_engine::model::Presentation;
use serde_json::{Value, json};

/// What a held save wrote: the presentation as it was, to tell whether it has changed since. DeckCraft's edits
/// replace the presentation's `Arc` (copy on write), and this one is shared with the session's, so any edit gives a
/// new pointer.
struct Written {
    token: u64,
    uid: u64,
    doc: Arc<Presentation>,
}

/// A session's latest held save. A newer hold replaces the older one, whose confirmation then leaves the presentation
/// unsaved.
#[derive(Default)]
pub(crate) struct Held {
    next: u64,
    written: Option<Written>,
}

/// Marks the active presentation unsaved, and answers `{token, keepsAll}`: the token for `loki.confirmSaved`, and
/// whether the engine had the presentation as saved. Only then can it be confirmed: a copy in a format that keeps
/// less (a PDF, pictures) leaves it unsaved, and `keepsAll` false tells that apart from a change made while copying.
pub(crate) fn hold(held: &mut Held, session: &mut Session) -> Value {
    held.next = held.next.wrapping_add(1);
    let Some(d) = session.active_mut() else {
        held.written = None;
        return json!({"token": held.next, "keepsAll": false});
    };
    let clean = !d.is_dirty();
    held.written = clean.then(|| Written { token: held.next, uid: d.uid, doc: Arc::clone(&d.doc) });
    // Unsaved: `saved_doc` only has to be another presentation than the one on screen.
    d.saved_doc = Arc::new(Presentation::default());
    json!({"token": held.next, "keepsAll": clean})
}

/// Marks the held presentation saved again: only if it is the one on screen and nothing has changed it since.
/// Answers `{saved}`.
pub(crate) fn confirm(held: &mut Held, session: &mut Session, params: &Value) -> Value {
    let token = params.get("token").and_then(Value::as_u64);
    let Some(written) = held.written.take_if(|w| Some(w.token) == token) else {
        return json!({"saved": false});
    };
    let Some(d) = session.active_mut() else { return json!({"saved": false}) };
    let saved = d.uid == written.uid && Arc::ptr_eq(&d.doc, &written.doc);
    if saved {
        d.saved_doc = Arc::clone(&d.doc);
    }
    json!({"saved": saved})
}
