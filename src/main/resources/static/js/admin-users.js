function confirmUserToggle(element) {
    var message = element.getAttribute('data-message') || 'Are you sure?';
    return confirm(message);
}
