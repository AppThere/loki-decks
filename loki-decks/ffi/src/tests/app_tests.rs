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
