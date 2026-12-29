(ns clojurelings.recursion2
  (:require [clojure.test :refer [deftest is]]
            [clojure.walk :as walk]))

;; Trees and arbitrarily nested data are traversed with structural recursion
;; or `clojure.walk/postwalk`.

;; TODO: Sum all numbers inside an arbitrarily nested vector/list structure.
;; Example: `[1 [2 [3 4] 5]]` -> `15`.
(defn sum-tree [node]
  ___)

;; TODO: Using `clojure.walk/postwalk`, replace the value of any map entry
;; whose key is in `secret-keys` (a set, e.g. `#{:password :pin}`) with `"[REDACTED]"`.
(defn redact-secrets [data secret-keys]
  ___)

;; Don't change the tests below!
(deftest tree-recursion-and-walk-test
  (is (= 15 (sum-tree [1 [2 [3 4] 5]])))
  (is (= 0 (sum-tree [])))
  (is (= {:user "ada"
          :password "[REDACTED]"
          :nested {:pin "[REDACTED]" :role :admin}}
         (redact-secrets {:user "ada"
                          :password "s3cr3t"
                          :nested {:pin "1234" :role :admin}}
                         #{:password :pin}))))
