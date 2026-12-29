(ns clojurelings.state2
  (:require [clojure.test :refer [deftest is]]))

;; Atoms support `:validator` (a predicate that rejects invalid states by
;; throwing `IllegalStateException`) and `add-watch` (notified AFTER each
;; successful transition, safely outside the retryable `swap!` function!).

;; TODO: Create an atom initialized to `initial` with a `:validator` ensuring
;; the value is always a non-negative integer (`#(and (integer? %) (>= % 0))`).
(defn make-non-neg-atom [initial]
  ___)

;; TODO: Attach a watch to `target-atom` that appends `[old-val new-val]`
;; to `history-atom` whenever `target-atom` changes.
(defn record-transitions! [target-atom history-atom]
  ___)

;; Don't change the tests below!
(deftest validators-and-watches-test
  (let [bal (make-non-neg-atom 100)
        history (atom [])]
    (record-transitions! bal history)
    (swap! bal - 40)
    (swap! bal + 15)
    (is (= 75 @bal))
    (is (thrown? IllegalStateException (swap! bal - 200)))
    (is (= 75 @bal))
    (is (= [[100 60] [60 75]] @history))))
