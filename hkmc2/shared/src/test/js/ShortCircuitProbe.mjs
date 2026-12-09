import client from "../mlscript-compile/ShortCircuitImport.mjs"

// The finally clause observes whether the import read threw before the local store.
let marker
try {
  client.beforeWrite(value => { marker = value })
  throw new Error("Expected an uninitialized import read")
} catch (error) {
  if (!(error instanceof ReferenceError)) throw error
}

// Each call passes this module's default export as an eager argument before its initialization.
export default [() => client.conjunction(false), () => client.disjunction(true)].map(read => {
  try {
    read()
    return false
  } catch (error) {
    if (error instanceof ReferenceError) return true
    throw error
  }
}).concat(marker)
