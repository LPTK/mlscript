function swap() {
  current = {tag: "replacement", swap}
  return this
}
let current = {tag: "original", swap}
export {current as default}
