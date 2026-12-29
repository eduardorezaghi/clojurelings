(ns clojurelings.macros2
  (:require [clojure.test :refer [deftest is]]))

;; Two essential macro tools:
;; - Unquote-splicing `~@body` splices a sequence of forms into the surrounding list.
;; - Auto-gensym `sym#` inside syntax-quote generates a unique local symbol so
;;   your macro never accidentally shadows the caller's variable!

;; TODO: Write a macro `(with-result-logged log-atom & body)` that:
;; 1. Evaluates all forms in `body` (in an implicit `do`) ONCE
;; 2. Stores the result in a hygienic local `res#`
;; 3. Appends `res#` to `log-atom` via `(swap! ~log-atom conj res#)`
;; 4. Returns `res#`.
(defmacro with-result-logged [log-atom & body]
  ___)

;; Don't change the tests below!
(deftest splicing-and-gensym-test
  (let [log (atom [])
        evals (atom 0)
        res 999]
    (is (= 42 (with-result-logged log
                (swap! evals inc)
                (+ 40 2))))
    (is (= [42] @log))
    ;; Body was evaluated only once, and caller's `res` was not shadowed!
    (is (= 1 @evals))
    (is (= 999 res))))
