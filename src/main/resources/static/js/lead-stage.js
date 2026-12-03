document.querySelectorAll("[data-lead-stage-form]").forEach((form) => {
    const stage = form.elements.namedItem("stage");
    const save = form.querySelector("button[type='submit']");
    const currentStage = stage.value;
    const updateSaveButton = () => { save.disabled = stage.value === currentStage; };

    stage.addEventListener("change", updateSaveButton);
    updateSaveButton();
});
