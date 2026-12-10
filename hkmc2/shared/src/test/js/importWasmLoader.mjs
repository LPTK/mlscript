export default function importWasmLoader(url) {
  const source = `export { default, wasmExports } from ${JSON.stringify(url)};`;
  return import("data:text/javascript," + encodeURIComponent(source));
}
