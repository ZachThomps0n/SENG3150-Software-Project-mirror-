import encoding from "k6/encoding";

function buildFakeToken() {
  const header = encoding.b64encode(
    JSON.stringify({ alg: "none", typ: "JWT" }),
    "rawurl",
  );

  const payload = encoding.b64encode(
    JSON.stringify({
      exp: Math.floor(Date.now() / 1000) + 3600,
    }),
    "rawurl",
  );

  return `${header}.${payload}.fakesignature`;
}

export async function setAuth(context, frontendUrl, token, userId = 1) {
  const origin = frontendUrl.replace(/\/+$/, "");
  const user = JSON.stringify({ userId: Number(userId), token });

  await context.addInitScript(`
    if (window.location.origin === ${JSON.stringify(origin)}) {
      localStorage.setItem("token", ${JSON.stringify(token)});
      localStorage.setItem("studybuddy_user", ${JSON.stringify(user)});
    }
  `);
}
