//! DeckCraft's own: a new slide is a second page to render.

use super::*;

#[test]
fn a_new_slide_is_a_new_page() {
    let s = loki_session_new();
    let before = call(s, "loki.surface", None)["result"]["pages"].as_u64().unwrap();
    let r = call(s, "engine.execute", Some(r#"{"command":"slide.new","params":{}}"#));
    assert_eq!(r["ok"], true, "{r}");
    let info = call(s, "loki.surface", None)["result"].clone();
    assert_eq!(info["pages"].as_u64().unwrap(), before + 1, "{info}");
    let (mut w, mut h, mut n) = (0, 0, 0);
    // SAFETY: valid session and out-pointers.
    let px = unsafe { loki_render_page(s, (before) as u32, 1.0, &mut w, &mut h, &mut n) };
    assert!(!px.is_null() && w > 100 && h > 100 && u64::from(n) == before + 1);
    unsafe { loki_buffer_free(px, w as usize * h as usize * 4) };
    unsafe { loki_session_free(s) };
}

fn exec(s: *mut LokiSession, command: &str, params: Value) -> Value {
    let r = call(s, "engine.execute", Some(&json!({"command": command, "params": params}).to_string()));
    assert_eq!(r["ok"], true, "{command}: {r}");
    r["result"].clone()
}

fn on(s: *mut LokiSession) -> Vec<String> {
    let st = call(s, "loki.commandState", None)["result"].clone();
    let on: Vec<String> = st["on"].as_array().unwrap().iter().map(|v| v.as_str().unwrap().to_string()).collect();
    let toggles = st["toggles"].as_array().unwrap();
    for id in &on {
        assert!(toggles.iter().any(|t| t == id.as_str()), "{id} is on but not a toggle");
    }
    on
}

#[test]
fn toggles_follow_the_selection_and_the_master_view() {
    let s = loki_session_new();
    let title = exec(s, "slide.inspect", json!({}))["shapes"][0]["id"].clone();
    exec(s, "text.edit", json!({"id": title}));
    exec(s, "text.insert", json!({"text": "Hello"}));
    exec(s, "text.selectAll", json!({}));
    assert!(!on(s).contains(&"format.bold".to_string()));
    exec(s, "format.bold", json!({"on": true}));
    exec(s, "format.alignRight", json!({}));
    let now = on(s);
    assert!(now.contains(&"format.bold".to_string()) && now.contains(&"format.alignRight".to_string()), "{now:?}");
    assert!(!now.contains(&"format.alignLeft".to_string()), "{now:?}");
    exec(s, "view.slideMaster", json!({}));
    assert!(on(s).contains(&"view.slideMaster".to_string()));
    exec(s, "view.closeMaster", json!({}));
    assert!(!on(s).contains(&"view.slideMaster".to_string()));
    unsafe { loki_session_free(s) };
}

#[test]
fn every_toggle_is_an_engine_command() {
    let s = loki_session_new();
    let ids: Vec<Value> = call(s, "engine.commands", None)["result"].as_array().unwrap().iter().map(|c| c["id"].clone()).collect();
    for t in call(s, "loki.commandState", None)["result"]["toggles"].as_array().unwrap() {
        assert!(ids.contains(t), "{t} is not an engine command");
    }
    unsafe { loki_session_free(s) };
}

#[test]
fn a_command_that_wants_a_file_asks_the_front_end_once() {
    let s = loki_session_new();
    // A presentation never saved has nowhere to go: Save asks for a file.
    exec(s, "file.save", json!({}));
    let asked = call(s, "loki.uiRequests", None)["result"].clone();
    assert_eq!(asked, json!([{"pickFile": "saveAs", "command": "file.save"}]));
    assert_eq!(call(s, "loki.uiRequests", None)["result"], json!([]));
    // A desktop-only command still says why it can't run here.
    let r = call(s, "engine.execute", Some(r#"{"command":"view.ruler"}"#));
    assert!(r["ok"] == false && r["error"].as_str().unwrap().contains("UI command"), "{r}");
    unsafe { loki_session_free(s) };
}

/// A fresh path for a presentation in the system's temporary folder.
fn temp_pptx(name: &str) -> String {
    let dir = std::env::temp_dir().join(format!("loki-decks-ffi-{}-{name}", std::process::id()));
    std::fs::create_dir_all(&dir).unwrap();
    dir.join("deck.pptx").to_string_lossy().into_owned()
}

fn dirty(s: *mut LokiSession) -> bool {
    exec(s, "file.info", json!({}))["dirty"].as_bool().unwrap()
}

#[test]
fn a_held_save_counts_as_saved_only_once_confirmed() {
    let s = loki_session_new();
    exec(s, "slide.new", json!({}));
    let path = temp_pptx("held");
    exec(s, "file.saveAs", json!({"path": path}));
    assert_eq!(exec(s, "file.info", json!({}))["path"], json!(path));
    assert!(!dirty(s), "the engine has it saved");
    let held = call(s, "loki.holdUnsaved", None)["result"].clone();
    assert_eq!(held["keepsAll"], true, "{held}");
    assert!(dirty(s), "unsaved while the copy is on its way");
    let r = call(s, "loki.confirmSaved", Some(&held.to_string()));
    assert_eq!(r["result"]["saved"], true, "{r}");
    assert!(!dirty(s));
    // The token is used up.
    assert_eq!(call(s, "loki.confirmSaved", Some(&held.to_string()))["result"]["saved"], false);
    unsafe { loki_session_free(s) };
}

#[test]
fn a_change_made_while_a_save_was_copied_leaves_it_unsaved() {
    let s = loki_session_new();
    exec(s, "file.saveAs", json!({"path": temp_pptx("changed")}));
    let held = call(s, "loki.holdUnsaved", None)["result"].clone();
    exec(s, "slide.new", json!({}));
    assert_eq!(call(s, "loki.confirmSaved", Some(&held.to_string()))["result"]["saved"], false);
    assert!(dirty(s));
    unsafe { loki_session_free(s) };
}

#[test]
fn an_unsaved_presentation_is_held_as_not_keeping_all() {
    let s = loki_session_new();
    exec(s, "slide.new", json!({}));
    let held = call(s, "loki.holdUnsaved", None)["result"].clone();
    assert_eq!(held["keepsAll"], false, "{held}");
    assert_eq!(call(s, "loki.confirmSaved", Some(&held.to_string()))["result"]["saved"], false);
    assert!(dirty(s));
    unsafe { loki_session_free(s) };
}

/// Each setting reads back in `loki.formValues` as its command takes it, so a form started from them sets the same
/// again.
#[test]
fn form_values_read_back_as_their_commands_take_them() {
    let s = loki_session_new();
    let shape = exec(s, "slide.inspect", json!({}))["shapes"][1]["id"].clone();
    exec(s, "text.edit", json!({"id": shape}));
    exec(s, "text.insert", json!({"text": "A year of small wins"}));
    exec(s, "text.exit", json!({}));
    exec(s, "selection.select", json!({"id": shape}));
    let before = exec(s, "loki.formValues", json!({}));
    let set = [
        ("format.font", json!({"family": "Georgia"}), "font", json!("Georgia")),
        ("format.size", json!({"size": 31}), "size", json!(31.0)),
        ("format.lineSpacing", json!({"lines": 1.5}), "lineSpacing", json!({"lines": 1.5})),
        ("shape.rename", json!({"name": "Strapline"}), "shapeName", json!("Strapline")),
        ("shape.altText", json!({"text": "The year in one line", "decorative": false}), "altText", json!("The year in one line")),
        ("shape.resize", json!({"w": 500, "h": 120}), "width", json!(500.0)),
        ("shape.rotate", json!({"deg": 30}), "rotation", json!(30.0)),
        ("slide.rename", json!({"name": "Opening"}), "slideName", json!("Opening")),
    ];
    for (command, params, _, _) in &set {
        exec(s, command, params.clone());
    }
    let values = exec(s, "loki.formValues", json!({}));
    for (command, _, field, expected) in &set {
        assert_ne!(before[*field], *expected, "{command}: the new presentation already had it");
        assert_eq!(values[*field], *expected, "{command} reads back as {field}: {values}");
    }
    unsafe { loki_session_free(s) };
}

/// With nothing selected there is no object or text to report, and reading changes nothing a save would keep.
#[test]
fn form_values_with_nothing_selected_name_only_the_slide() {
    let s = loki_session_new();
    let values = exec(s, "loki.formValues", json!({}));
    assert_eq!(values.as_object().map(|o| o.keys().cloned().collect::<Vec<_>>()), Some(vec!["slideName".to_string()]), "{values}");
    assert_eq!(exec(s, "file.info", json!({}))["dirty"], false);
    unsafe { loki_session_free(s) };
}
