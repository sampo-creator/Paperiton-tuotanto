function uploadFile() {
try{
	alert("hei");
        ACCESS_TOKEN = "DROPBOX_TOKEN_POISTETTU";

				alert("fetching dropbox");
		var dbx = new Dropbox.Dropbox({accessToken: ACCESS_TOKEN});
//		var dbx = new Dropbox({ accessToken: ACCESS_TOKEN });
				alert("fetched dropbox: " + dbx);
}
catch(err) {
				console.error(err);
				alert("error: " + err);
}
}